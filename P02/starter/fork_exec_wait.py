"""POSIX-only demonstration of fork(), execv(), and waitpid()."""

from __future__ import annotations

import os
import sys


CHILD_PROGRAM = r'''
import os
print(f"EXEC CHILD: PID={os.getpid()} PPID={os.getppid()}", flush=True)
input("EXEC CHILD: press Enter to exit: ")
raise SystemExit(0)
'''


def main() -> int:
    if os.name != "posix":
        print("This optional demonstration requires POSIX fork()/waitpid(); use the supplied trace on Windows.")
        return 0

    print("POSIX PARENT: calling fork()", flush=True)
    child_pid = os.fork()
    if child_pid == 0:
        os.execv(sys.executable, [sys.executable, "-u", "-c", CHILD_PROGRAM])
        raise AssertionError("execv should replace the child process image")

    print(f"POSIX PARENT: fork() returned child PID={child_pid}; waiting with waitpid()", flush=True)
    waited_pid, status = os.waitpid(child_pid, 0)
    if os.WIFEXITED(status):
        exit_code = os.WEXITSTATUS(status)
        print(f"POSIX PARENT: waitpid() reaped PID={waited_pid}; exit code={exit_code}", flush=True)
        return exit_code
    if os.WIFSIGNALED(status):
        print(f"POSIX PARENT: child was terminated by signal {os.WTERMSIG(status)}", flush=True)
        return 1
    print("POSIX PARENT: child ended in an unhandled state", flush=True)
    return 1


if __name__ == "__main__":
    raise SystemExit(main())

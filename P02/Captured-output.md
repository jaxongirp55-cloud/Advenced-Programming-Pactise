# P02 Captured-output Guide

Values in angle brackets are placeholders, not measurements from a student's computer.

## Original starter run (EXIT_CODE = 7)
~~~text
PARENT: starting child with this Python runtime: <python-executable>
PARENT: child PID is <CHILD_PID>; waiting for it to exit.
CHILD: started
CHILD: PID=<CHILD_PID> PPID=<PARENT_PID>
CHILD: platform=<Windows-or-Linux-or-macOS> Python=<version>
CHILD: CPU phase for 0.75 seconds...
CHILD: CPU phase complete (<iteration-count> loop iterations).
CHILD: press Enter to continue and write synthetic lab output:
CHILD: wrote synthetic data to output/child-result.txt
CHILD: exiting with code 7.
PARENT: wait() returned; child exit code was 7.
PARENT: non-zero is intentional in this lab; the parent reports it and exits normally.
~~~

Expected saved-file fields:
~~~text
P02 synthetic lab output
child_pid=<CHILD_PID>
parent_pid=<PARENT_PID>
platform=<platform>
cpu_iterations=<iteration-count>
requested_exit_code=7
~~~

## Changed run (EXIT_CODE = 0)
The changed child prints exit code 0; the parent reports child exit code was 0 and the saved file contains requested_exit_code=0.

## POSIX fork/exec/wait example
On Linux/macOS the optional starter/fork_exec_wait.py prints the PID returned by fork(), then the new child image prints its PID/PPID. After Enter, the parent reports that waitpid() reaped the child. Windows users must not run this POSIX-only demonstration.

## Interpretation cautions
- Placeholder PIDs and iteration counts are not evidence.
- Process state and resource readings must be captured while the child waits for input.
- Terminal print order is not a trace of every scheduler decision.
- A successful text-file write does not prove power-loss durability.

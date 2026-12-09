"""Parent program for the completed Step 8 child variant."""

from __future__ import annotations

import subprocess
import sys
from pathlib import Path


def main() -> int:
    child_path = Path(__file__).with_name("child.py")
    command = [sys.executable, "-u", str(child_path)]
    print(f"PARENT: starting changed child with Python runtime: {sys.executable}", flush=True)
    child = subprocess.Popen(command)
    print(f"PARENT: child PID is {child.pid}; waiting for it to exit.", flush=True)
    try:
        exit_code = child.wait()
    except KeyboardInterrupt:
        print("\nPARENT: Ctrl+C received; terminating only this lab child.", flush=True)
        if child.poll() is None:
            child.terminate()
        exit_code = child.wait()
    print(f"PARENT: wait() returned; child exit code was {exit_code}.", flush=True)
    return 0 if exit_code == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())

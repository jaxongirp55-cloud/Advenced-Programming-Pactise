# P02 — Operating Systems: Watch a Process Live

**Scenario:** A fictional university enrolment service uses a small helper process to illustrate runtime behaviour. This is not an enrolment application and does not access student records.  
**Language:** Python 3.10+; standard library only.

## Tasks covered
1. Trace a file request across the user-mode/kernel-mode boundary.
2. Run a parent process that starts a child and waits for it.
3. Observe the child PID and PPID while it waits for terminal input.
4. Explain new, runnable/running, waiting/blocked, exited and reaped states.
5. Compare portable process creation with POSIX fork(), execv() and waitpid().
6. Change EXIT_CODE from 7 to 0, predict the result and verify it.
7. Write a provisional runtime ADR.

## Files
- starter/parent.py — starts the child with the same Python interpreter and waits for its exit status.
- starter/child.py — performs bounded CPU work, waits for Enter and writes synthetic output.
- starter/fork_exec_wait.py — optional POSIX-only process-creation demonstration.
- changed/ — completed Step 8 variant with EXIT_CODE = 0.
- tests/ — standard-library regression tests for both exit-code variants.
- Worksheet.md — explanatory worksheet and evidence notes.
- ADR-001-runtime-choice.md — provisional runtime decision and trade-offs.
- Captured-output.md — expected output shape; sample PIDs are placeholders, not measurements.

## Windows PowerShell
~~~powershell
py -3 --version
py -3 starter\parent.py
~~~

When CHILD: press Enter... appears, leave that terminal open. In a second PowerShell window replace <PID> with the child PID shown in the first terminal:

~~~powershell
Get-Process -Id <PID> | Select-Object Id,ProcessName,@{Name='CPUSeconds';Expression={$_.CPU}},@{Name='WorkingSetBytes';Expression={$_.WorkingSet64}},VirtualMemorySize64,@{Name='ThreadCount';Expression={$_.Threads.Count}},Handles
Get-CimInstance Win32_Process -Filter "ProcessId = <PID>" | Select-Object ProcessId,ParentProcessId,Name,CommandLine
~~~

Return to the first terminal and press Enter. Then inspect the saved synthetic file:

~~~powershell
Get-Content output\child-result.txt
~~~

Windows does not provide POSIX fork(); use the supplied comparison trace rather than running fork_exec_wait.py on Windows.

## Linux / macOS
~~~bash
python3 --version
python3 starter/parent.py
~~~

While the child waits for input, use a second terminal:

~~~bash
ps -o pid,ppid,stat,%cpu,vsz,rss,nlwp,comm -p <PID>
~~~

Press Enter in the first terminal and read output/child-result.txt. On POSIX the optional creation demonstration is:

~~~bash
python3 starter/fork_exec_wait.py
~~~

## Step 8 — Controlled change
The original starter deliberately uses EXIT_CODE = 7. The completed variant in changed/child.py uses EXIT_CODE = 0; run it with:

~~~powershell
py -3 changed\parent.py
~~~

or:

~~~bash
python3 changed/parent.py
~~~

Expected difference: the parent reports child exit code 0, and the synthetic output file records requested_exit_code=0.

## Tests
No third-party packages are required:

~~~powershell
py -3 -m unittest discover -s tests -v
~~~

or:

~~~bash
python3 -m unittest discover -s tests -v
~~~

The tests check the bounded CPU helper, the preserved original exit code and both end-to-end child runs. They do not replace live process inspection on your own computer.

## Evidence honesty
A PID, memory reading, scheduler state and CPU reading are machine- and time-specific. The committed worksheet labels the Linux container observation separately; replace it with observations from your own Windows laptop before claiming a Windows process inspection. A sample trace is not a live measurement. The generated output/child-result.txt is ignored by Git because its values change on every run.

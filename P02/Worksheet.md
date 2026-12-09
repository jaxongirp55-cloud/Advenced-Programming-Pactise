# P02 Worksheet — Watch a Process Live

**Scenario:** A fictional university enrollment system needs accurate lab-seat capacity. The parent/child program is only an OS helper experiment; it is not an enrollment app and reads no student data.

## 1. Environment and roles
- Runtime: Python 3.13.5 was available in the Linux container used for repository verification.
- Packages: none; the lab uses Python's standard library.
- Local student computer: not observed. On Windows, record py -3 --version and use the PowerShell commands in README.md.
- Operator/Observer rotation belongs to the classroom exercise. No partner identity or live pair session was supplied, so no person is named here.

## 2. Trace a file write across the user/kernel boundary
1. The child creates synthetic values such as PID, PPID, platform and loop count in its process memory (RAM).
2. Python's Path.write_text() requests that the operating system write bytes to output/child-result.txt.
3. The request crosses from user-mode library code into protected operating-system filesystem services (kernel mode).
4. The operating system returns control to the process after the write request completes.
5. The file can then be reopened and read as a saved record.

The bounded CPU loop runs in user mode. Process variables in RAM are temporary working data; a file is a separate saved object managed by the OS. A successful write_text() call does not prove that data has passed through every storage cache or will survive sudden power loss.

## 3. Parent/child execution and process observation
- subprocess.Popen() asks the operating system to start the child program.
- sys.executable selects the same Python interpreter that started the parent.
- child.pid exposes the OS process ID for the child.
- child.wait() blocks the parent until the child exits and returns its exit status.
- os.getpid() and os.getppid() let the child print its own PID and its parent's PID.
- input() blocks the child while it waits for terminal input; the parent is also waiting in child.wait().

**Linux container observation (not the student's Windows laptop):** the parent printed child PID 660 and the child printed PPID 650. A live ps snapshot for that PID was:

~~~text
660 650 Sl 121 415944 95504 10 python3
~~~

Columns are PID, PPID, STAT, %CPU, VSZ KiB, RSS KiB, NLWP and command. Sl is consistent with an interruptible sleeping process with multiple threads while the child is waiting for terminal input. %CPU is a process statistic averaged over its lifetime; it is not proof of instantaneous CPU use. These IDs and measurements belong only to this Linux-container run. No Windows laptop measurement is claimed. Replace this section with your actual PID and process-inspection output before submitting your own evidence.

## 4. Process lifecycle
~~~text
new
  | Popen creates/starts the child
  v
runnable <--> running
  | bounded CPU loop runs for about 0.75 seconds
  v
waiting / blocked
  | input("press Enter...") has not received Enter yet
  v
runnable <--> running
  | Enter arrives; child writes synthetic file and returns EXIT_CODE
  v
exited
  | parent returns from child.wait() and collects the status
  v
reaped / child status collected by parent
~~~

A process can move between runnable and running many times. Terminal print order does not reveal exact scheduler decisions. Ready/runnable means eligible to run; running means using a CPU; waiting/blocked means it cannot continue until an event occurs. Reaping is the POSIX term for collecting a terminated child's status; Popen.wait() performs the practical wait-and-collect purpose here.

## 5. Windows and POSIX process creation
| Windows portable lab | POSIX example |
|---|---|
| subprocess.Popen() starts a child using a Windows-supported mechanism | fork() creates a child process |
| The child starts the selected Python interpreter as a separate program | Child calls execv() to replace its process image |
| child.wait() waits and returns the exit code | Parent calls waitpid(child_pid, 0) and inspects status |
| Windows does not provide POSIX fork() | POSIX systems provide fork() and waitpid() |

Do not describe Popen() as always using fork(); the underlying mechanism is platform-dependent. Windows users should use the supplied trace and run the portable program locally.

## 6. Controlled change — EXIT_CODE 7 to 0
**Prediction:** after changing EXIT_CODE from 7 to 0, the parent reports child exit code 0 and the output file contains requested_exit_code=0.

**Change:** starter/child.py stays unchanged at 7. changed/child.py is the completed Step 8 variant with EXIT_CODE=0, so both outcomes can be compared.

**Verification:** standard-library tests run each variant in a temporary directory, send Enter through standard input and assert the parent output and saved file contain the expected exit code. See tests/.

## 7. Provisional runtime ADR
The provisional choice is Java, provided the lecturer approves it and the team standardises on one supported JDK. Verify the permitted language, each laptop's toolchain compatibility and a successful shared build. Benefits: one common language/runtime/build setup. Trade-off: JDK/IDE setup and possible version mismatch. See ADR-001-runtime-choice.md.

The parent waits because it needs the child's exit result before reporting the helper outcome. That makes the parent blocked while the child waits, so this is suitable for the demonstration but not necessarily for a high-throughput server request path.

## 8. Review and reflection
- Cleanup targets only the child process created by this parent.
- Generated output contains synthetic labels only; it stores no student/customer records.
- PIDs and memory/CPU readings are machine- and time-specific; do not copy a sample as your own measurement.
- Before personal submission, add your actual OS, Python version, child PID, parent PID and process-inspection output, and record the real Operator/Observer contribution.

**Next question:** How could an application coordinate independent requests without blocking a request handler unnecessarily?

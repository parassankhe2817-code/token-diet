# Token-Diet — preview run doc

Spring Boot (Maven) backend. There is **no frontend and no package.json** — the
"dev server" for the Preview tab is the backend API itself, served from the
Spring Boot fat jar. No `.env.local` or secret files exist; all config comes
from env vars with safe defaults (API keys are only needed for the LLM
endpoint and never for booting).

## Reproduce the artifacts

A fresh checkout needs one artifact: the runnable jar. Build it with the
Maven wrapper (no system Maven required):

```bash
# CRITICAL: the machine's default JAVA_HOME points at a JRE 8, which cannot
# compile/run this project. Point Maven at a real JDK (17+):
export JAVA_HOME="/c/Program Files/Java/jdk-26.0.1"

./mvnw package -DskipTests
# -> target/token-diet-0.1.0-SNAPSHOT.jar
```

Note: do not run `./mvnw package` while the jar is being executed on Windows —
the file lock makes the build fail with "no main manifest attribute".

## Run the server

Two gotchas specific to this machine:

1. The user-level env var `PORT` is set to `62785` (and that port is occupied),
   which overrides Spring's `${PORT:8080}` default. Always pass the port
   explicitly.
2. `java` on PATH is a JRE 8 — use the JDK 26 executable by full path.

Detached start (Windows, outlives the shell), logging to distinct stdout/stderr
files (PowerShell refuses one path for both):

```powershell
powershell -NoProfile -Command "$p = Start-Process -FilePath 'C:\Program Files\Java\jdk-26.0.1\bin\java.exe' -ArgumentList '-jar','target\token-diet-0.1.0-SNAPSHOT.jar','--server.port=8080' -WorkingDirectory 'C:\Users\DELL\Desktop\Problem4' -RedirectStandardOutput 'C:\Users\DELL\Desktop\Problem4\.freebuff\preview-3f7a1726-b934-4381-8388-6740be500254.log' -RedirectStandardError 'C:\Users\DELL\Desktop\Problem4\.freebuff\preview-3f7a1726-b934-4381-8388-6740be500254.log.err' -WindowStyle Hidden -PassThru; Write-Output $p.Id"
```

Verify and register:

- `curl http://localhost:8080/api/health` → `{"status":"UP","service":"token-diet"}`
- `register_preview` with url `http://localhost:8080` and the printed pid.

For a real LLM answer, start with `LLM_API_KEY` (or `TOKEN_DIET_API_KEY`)
set; without it `/api/ask` returns 502 with a clear message while
`/api/health`, upload, and search keep working.

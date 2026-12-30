@echo off
setlocal

where mvn.cmd >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    mvn.cmd -q javafx:run
    exit /b %ERRORLEVEL%
)

set "MAVEN_CMD="
for /d %%D in ("%ProgramFiles%\JetBrains\IntelliJ IDEA *") do (
    if exist "%%D\plugins\maven\lib\maven3\bin\mvn.cmd" set "MAVEN_CMD=%%D\plugins\maven\lib\maven3\bin\mvn.cmd"
)

if defined MAVEN_CMD (
    "%MAVEN_CMD%" -q javafx:run
    exit /b %ERRORLEVEL%
)

echo Maven wurde nicht gefunden. Installiere Maven oder starte das Projekt in IntelliJ IDEA mit der Main-Klasse lefty.LeftyApplication.
exit /b 1

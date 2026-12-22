@echo off
setlocal
cd /d "%~dp0\.."
call .\mvnw.cmd -B clean verify
exit /b %ERRORLEVEL%

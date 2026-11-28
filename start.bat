@echo off
cd /d "%~dp0"
setlocal
chcp 65001 >nul
if exist "%USERPROFILE%\.jdks\openjdk-26.0.2.1\bin\javac.exe" set "PATH=%USERPROFILE%\.jdks\openjdk-26.0.2.1\bin;%PATH%"
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 goto end
echo Starting library...
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out Main
:end
pause

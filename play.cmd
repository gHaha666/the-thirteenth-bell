@echo off
cd /d "%~dp0"
call mvnw.cmd -q package
if errorlevel 1 (
  pause
  exit /b 1
)
java -jar target\bell.jar
if errorlevel 1 pause

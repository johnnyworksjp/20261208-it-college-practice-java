@echo off
setlocal DisableDelayedExpansion
set "PROJECT_DIR=%~dp0"
set "CLASS_DIR=%PROJECT_DIR%build\classes"

if not "%~2"=="" goto usage
if /i "%~1"=="--help" goto help
set "CSV_FILE=%~1"
if not defined CSV_FILE set "CSV_FILE=%PROJECT_DIR%data\customer_list.csv"

where javac >nul 2>&1
if errorlevel 1 (
  echo JDK 17 or later is required. Add its bin directory to PATH. 1>&2
  exit /b 1
)
if not exist "%CLASS_DIR%\" mkdir "%CLASS_DIR%"
if not exist "%CLASS_DIR%\" exit /b 1

javac -encoding UTF-8 -d "%CLASS_DIR%" -sourcepath "%PROJECT_DIR%src" "%PROJECT_DIR%src\jp\co\example\sales\DirectMailApp.java"
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp "%CLASS_DIR%" jp.co.example.sales.DirectMailApp "%CSV_FILE%"
exit /b %errorlevel%

:usage
echo Usage: run.cmd [customer_list.csv] 1>&2
exit /b 2

:help
echo Usage: run.cmd [customer_list.csv]
exit /b 0

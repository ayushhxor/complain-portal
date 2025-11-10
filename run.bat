@echo off
setlocal EnableDelayedExpansion

REM Compile sources
set SRC=src
set OUT=out

if not exist "%OUT%" mkdir "%OUT%"

echo Compiling Java sources...
javac -d "%OUT%" -encoding UTF-8 ^
  %SRC%\hostel\App.java ^
  %SRC%\hostel\model\Complaint.java ^
  %SRC%\hostel\store\InMemoryStore.java ^
  %SRC%\hostel\ui\LoginPanel.java ^
  %SRC%\hostel\ui\StudentDashboardPanel.java ^
  %SRC%\hostel\ui\AdminDashboardPanel.java ^
  %SRC%\hostel\ui\components\ComplaintTableModel.java

if errorlevel 1 (
  echo.
  echo Build failed.
  exit /b 1
)

echo.
echo Running app...
java -cp "%OUT%" hostel.App

endlocal



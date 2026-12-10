@echo off
REM Compiles and runs LIFE-LINK without Maven (Windows).
REM Put mysql-connector-j-<version>.jar in the lib\ folder first.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d out -cp "lib\*" @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  del sources.txt
  pause
  exit /b 1
)
del sources.txt
java -cp "out;lib\*" com.lifelink.Main
pause

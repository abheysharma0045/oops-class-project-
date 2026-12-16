@echo off
REM Compile and run (Windows). Needs JDK installed and a sqlite-jdbc jar inside lib\
if not exist bin mkdir bin
javac -d bin src\*.java
java -cp "bin;lib\*" MainFrame
pause

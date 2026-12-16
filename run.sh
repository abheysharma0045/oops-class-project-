#!/bin/bash
# Compile and run (Linux / macOS). Needs JDK installed and a sqlite-jdbc jar inside lib/
mkdir -p bin
javac -d bin src/*.java
java -cp "bin:lib/*" MainFrame

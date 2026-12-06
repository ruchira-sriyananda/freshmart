@echo off
title FreshMart CLI System
color 0A
cd /d %~dp0

if not exist "target\classes" mkdir "target\classes"

echo [INFO] Compiling FreshMart Java Source Files...
javac -d target/classes -encoding UTF-8 -cp "target/classes;lib/*;target/dependency/*" src/main/java/freshmart/*.java src/main/java/model/*.java src/main/java/pattern/builder/*.java src/main/java/pattern/decorator/*.java src/main/java/pattern/observer/*.java src/main/java/pattern/state/*.java src/main/java/pattern/strategy/*.java src/main/java/repository/*.java src/main/java/service/*.java src/main/java/view/*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed! Please ensure Java JDK 17+ is installed.
    pause
    exit /b %errorlevel%
)

cls
echo [INFO] Launching FreshMart CLI System...
java --enable-native-access=ALL-UNNAMED -cp "target/classes;lib/*;target/dependency/*" freshmart.K2636550_Main
pause

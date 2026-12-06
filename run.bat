@echo off
title FreshMart CLI System
color 0A
cd /d %~dp0

if not exist "target\classes" mkdir "target\classes"

echo [INFO] Compiling FreshMart...
where ant >nul 2>nul
if %errorlevel%==0 (
    call ant compile >nul 2>&1
) else (
    javac -d target/classes -encoding UTF-8 -cp "target/classes;target/dependency/*;%USERPROFILE%\.m2\repository\org\xerial\sqlite-jdbc\3.45.1.0\sqlite-jdbc-3.45.1.0.jar;%USERPROFILE%\.m2\repository\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar" src/main/java/freshmart/K2636550_Main.java src/main/java/model/*.java src/main/java/pattern/*/*.java src/main/java/repository/*.java src/main/java/service/*.java src/main/java/view/*.java >nul 2>&1
)

cls
echo [INFO] Launching FreshMart...
java --enable-native-access=ALL-UNNAMED -cp "target/classes;target/dependency/*;%USERPROFILE%\.m2\repository\org\xerial\sqlite-jdbc\3.45.1.0\sqlite-jdbc-3.45.1.0.jar;%USERPROFILE%\.m2\repository\org\slf4j\sqlite-jdbc\3.45.1.0\sqlite-jdbc-3.45.1.0.jar;%USERPROFILE%\.m2\repository\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar" freshmart.K2636550_Main
pause

@echo off
title FreshMart CLI System
color 0A
cd /d %~dp0
echo [INFO] Compiling FreshMart...
call ant compile >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %errorlevel%
)
cls
:: Run Java directly without Ant [java] prefixes for clean NetBeans-like output quality
java --enable-native-access=ALL-UNNAMED -cp "target/classes;target/dependency/*;%USERPROFILE%\.m2\repository\org\xerial\sqlite-jdbc\3.45.1.0\sqlite-jdbc-3.45.1.0.jar;%USERPROFILE%\.m2\repository\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar" freshmart.K2636550_Main
pause

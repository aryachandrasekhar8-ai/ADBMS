@echo off
title Compile Student Complaint System
echo Compiling Java classes with MySQL Connector...
if not exist "web\WEB-INF\classes" mkdir "web\WEB-INF\classes"

javac -cp "lib\mysql-connector-j.jar;lib\servlet-api.jar" -d "web\WEB-INF\classes" src\com\complaint\model\*.java src\com\complaint\dao\*.java src\com\complaint\server\*.java

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Compilation completed successfully into web\WEB-INF\classes!
) else (
    echo [ERROR] Compilation failed.
)
pause

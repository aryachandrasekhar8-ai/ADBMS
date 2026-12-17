@echo off
title Student Complaint Management System - ADBMS Practical
echo =====================================================================
echo   STUDENT COMPLAINT MANAGEMENT SYSTEM (26MCD1L211)
echo   ADBMS Practical Project: MySQL 8.0, JDBC Connector, Java Web
echo =====================================================================
echo.
echo Compiling source files...
if not exist "web\WEB-INF\classes" mkdir "web\WEB-INF\classes"
javac -cp "lib\mysql-connector-j.jar;lib\servlet-api.jar" -d "web\WEB-INF\classes" src\com\complaint\model\*.java src\com\complaint\dao\*.java src\com\complaint\server\*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed. Ensure JDK is installed.
    pause
    exit /b %ERRORLEVEL%
)

echo [SUCCESS] Compilation completed successfully.
echo.
echo Starting Student Complaint System on http://localhost:8085 ...
echo (Press Ctrl+C anytime to stop).
echo.

java -cp "web\WEB-INF\classes;lib\mysql-connector-j.jar;lib\servlet-api.jar" com.complaint.server.StudentComplaintServer
pause

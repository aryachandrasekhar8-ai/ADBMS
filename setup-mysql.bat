@echo off
title Setup MySQL Database - Student Complaint System
echo =====================================================================
echo   IMPORTING SCHEMA.SQL INTO LOCAL MYSQL DATABASE
echo =====================================================================
echo.
echo This script imports database\schema.sql into your running MySQL server.
echo.
set /p MYSQL_PASS="Enter your MySQL root password (leave blank and press Enter if none): "

if "%MYSQL_PASS%"=="" (
    mysql -u root < database\schema.sql
) else (
    mysql -u root -p%MYSQL_PASS% < database\schema.sql
)

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Database student_complaint_db created and seeded successfully!
) else (
    echo.
    echo [NOTE] If mysql command was not found in PATH, you can open MySQL Workbench
    echo or run MySQL Shell and execute the file: database\schema.sql
)
echo.
pause

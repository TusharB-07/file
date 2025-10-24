@echo off
REM Compile the Java files
echo Compiling Java source files...
javac -cp ".;flatlaf.jar" Main.java FileOrganizerUI.java

REM Check if compilation was successful
if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b %errorlevel%
)

REM Run the Java application
echo Running File Organizer...
java -cp ".;flatlaf.jar" Main

pause

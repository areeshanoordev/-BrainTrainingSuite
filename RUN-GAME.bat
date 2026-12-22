@echo off
cd /d "%~dp0"
echo Compiling game...
if not exist build\classes mkdir build\classes
javac -cp lib\sqlite-jdbc.jar -d build\classes src\com\mycompany\braintrainingsuite\*.java
if errorlevel 1 goto :error
echo Starting game...
java -cp build\classes;lib\sqlite-jdbc.jar com.mycompany.braintrainingsuite.BrainTrainingSuite
goto :end
:error
echo Compile error. Screenshot bhej dein.
:end
pause

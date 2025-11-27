@echo off
echo Building Fuzzy Logic Library...
if not exist "out" mkdir out
javac -d out -sourcepath src/main/java src/main/java/**/*.java
if %ERRORLEVEL% EQU 0 (
    echo Build successful!
    echo Run with: java -cp out casestudy.CarBrakingDemo
) else (
    echo Build failed!
)


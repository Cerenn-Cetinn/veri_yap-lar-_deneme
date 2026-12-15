@echo off
cd /d "%~dp0"
chcp 65001 >nul
set FX_LIB=C:\Users\Ceren\javafx-sdk\javafx-sdk-21.0.5\lib
if not exist out\ui mkdir out\ui
javac --release 21 --module-path "%FX_LIB%" --add-modules javafx.controls -encoding UTF-8 -d out src\auth\*.java src\model\*.java src\datastructures\*.java src\storage\*.java src\ui\*.java src\Main.java
if errorlevel 1 (
    pause
    exit /b 1
)
copy /Y src\ui\style.css out\ui\style.css >nul
java --module-path "%FX_LIB%" --add-modules javafx.controls -cp out Main

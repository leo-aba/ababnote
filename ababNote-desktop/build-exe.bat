@echo off
setlocal

cd /d "%~dp0"

set "APP_NAME=abas note"
set "MAIN_CLASS=com.stickynotes.Main"
set "JAR_NAME=StickyNotes-0.0.2.jar"
set "OUTPUT_DIR=dist"
set "APP_VERSION=0.0.2"

if exist "%OUTPUT_DIR%" (
    rmdir /s /q "%OUTPUT_DIR%"
)

echo [1/3] Building jar with Maven...
call mvn clean package
if errorlevel 1 (
    echo.
    echo Maven build failed.
    exit /b 1
)

if not exist "target\%JAR_NAME%" (
    echo.
    echo Jar not found: target\%JAR_NAME%
    exit /b 1
)

if exist "C:\Program Files\Java\jdk-21\bin\jpackage.exe" (
    set "JPACKAGE_EXE=C:\Program Files\Java\jdk-21\bin\jpackage.exe"
) else (
    set "JPACKAGE_EXE=jpackage"
)

echo [2/3] Packaging Windows installer...
"%JPACKAGE_EXE%" ^
--type exe ^
--name "%APP_NAME%" ^
--input target ^
--main-jar "%JAR_NAME%" ^
--main-class "%MAIN_CLASS%" ^
--dest "%OUTPUT_DIR%" ^
--vendor "abab" ^
--app-version "%APP_VERSION%" ^
--win-shortcut ^
--win-menu ^
--win-dir-chooser

if errorlevel 1 (
    echo.
    echo jpackage failed.
    exit /b 1
)

echo [3/3] Done.
echo Installer created in "%OUTPUT_DIR%".

endlocal
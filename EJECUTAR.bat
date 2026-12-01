@echo off
setlocal
cd /d "%~dp0"

set "JDK_BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
if not defined JDK_BIN (
    for /f "delims=" %%J in ('where javac 2^>nul') do if not defined JDK_BIN set "JDK_BIN=%%~dpJ."
)
if not defined JDK_BIN if exist "%ProgramFiles%\Java\latest\bin\javac.exe" set "JDK_BIN=%ProgramFiles%\Java\latest\bin"
if not defined JDK_BIN (
    for /d %%D in ("%ProgramFiles%\Java\jdk-*") do if exist "%%~fD\bin\javac.exe" set "JDK_BIN=%%~fD\bin"
)
if not defined JDK_BIN (
    echo Instala el JDK 17 o posterior y configura JAVA_HOME o el PATH.
    pause
    exit /b 1
)

if not exist out mkdir out
"%JDK_BIN%\javac.exe" --release 17 -encoding UTF-8 -d out -sourcepath src\main\java src\main\java\pe\unaj\pryprestamoequipos\Main.java
if errorlevel 1 (
    echo No se pudo compilar el proyecto. Verifica que el JDK sea 17 o posterior.
    pause
    exit /b 1
)

"%JDK_BIN%\java.exe" -cp out pe.unaj.pryprestamoequipos.Main
if errorlevel 1 (
    pause
    exit /b 1
)
endlocal

@echo off
rem Renkli pencereyi acar. Java 11 veya ustu gerekir.
setlocal
set "BULUNAN="
if defined JAVA_HOME call :dene "%JAVA_HOME%\bin"
for /f "delims=" %%J in ('where javaw 2^>nul') do call :dene "%%~dpJ."
for /d %%K in ("%USERPROFILE%\.jdks\*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\Java\*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\Eclipse Adoptium\*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\Microsoft\jdk*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\JetBrains\*") do call :dene "%%K\jbr\bin"
if not defined BULUNAN (
    echo Java 11 veya ustu bulunamadi.
    echo Java kurduktan sonra bu dosyaya tekrar cift tikla.
    pause
    exit /b 1
)
start "" "%BULUNAN%" -Dfile.encoding=UTF-8 -jar "%~dp0uygulama\dosya-duzenleyici.jar"
exit /b 0

:dene
rem --version secenegini Java 8 tanimaz, boylece eski surumler elenir
if defined BULUNAN exit /b 0
if not exist "%~1\javaw.exe" exit /b 0
"%~1\java.exe" --version >nul 2>&1 || exit /b 0
set "BULUNAN=%~1\javaw.exe"
exit /b 0

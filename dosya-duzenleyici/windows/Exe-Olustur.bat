@echo off
rem Java kurulu olmayan bilgisayarlarda da acilan .exe uygulamasini olusturur.
rem Bu dosyayi calistirmak icin JDK 17 veya ustu gerekir.
setlocal
set "BULUNAN="
if exist "%~dp0cikti\Dosya Duzenleyici" (
    echo Uygulama zaten var: cikti\Dosya Duzenleyici
    echo Yeniden olusturmak icin once o klasoru sil.
    pause
    exit /b 1
)
if defined JAVA_HOME call :dene "%JAVA_HOME%\bin"
for /f "delims=" %%J in ('where jpackage 2^>nul') do call :dene "%%~dpJ."
for /d %%K in ("%USERPROFILE%\.jdks\*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\Java\*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\Eclipse Adoptium\*") do call :dene "%%K\bin"
for /d %%K in ("%ProgramFiles%\Microsoft\jdk*") do call :dene "%%K\bin"
if not defined BULUNAN (
    echo jpackage bulunamadi. JDK 17 veya ustunu kur.
    pause
    exit /b 1
)
echo Olusturuluyor, biraz bekle...
"%BULUNAN%" --type app-image --name "Dosya Duzenleyici" --app-version 1.0 --input "%~dp0uygulama" --main-jar dosya-duzenleyici.jar --main-class RenkliArayuz --add-modules java.desktop --java-options -Dfile.encoding=UTF-8 --icon "%~dp0simge.ico" --dest "%~dp0cikti"
if errorlevel 1 (
    echo Olusturulamadi, yukaridaki hataya bak.
    pause
    exit /b 1
)
echo Hazir: cikti\Dosya Duzenleyici\Dosya Duzenleyici.exe
pause
exit /b 0

:dene
if defined BULUNAN exit /b 0
if exist "%~1\jpackage.exe" set "BULUNAN=%~1\jpackage.exe"
exit /b 0

@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo javac tidak ditemukan. Pasang JDK 17 atau lebih baru dan pastikan ada di PATH.
  exit /b 1
)

rem Tolak JDK yang terlalu lama dengan pesan yang jelas (bukan error javac yang membingungkan).
for /f "tokens=2" %%v in ('javac -version 2^>^&1') do set "javacver=%%v"
for /f "tokens=1,2 delims=._-" %%a in ("!javacver!") do (
  if "%%a"=="1" (set "javamajor=%%b") else (set "javamajor=%%a")
)
if not defined javamajor set "javamajor=0"
if !javamajor! LSS 17 (
  echo JDK terpasang versi !javacver!, proyek ini butuh JDK 17 atau lebih baru.
  echo Perbarui JDK lalu jalankan build.bat lagi.
  exit /b 1
)

if exist out rmdir /s /q out
if exist docs\javadoc rmdir /s /q docs\javadoc
mkdir out
mkdir docs\javadoc

del /q sources.txt 2>nul
rem Path ditulis dengan "/" karena parser @argfile javac memperlakukan "\" sebagai escape.
for /r "src" %%f in (*.java) do (
  set "srcfile=%%f"
  echo "!srcfile:\=/!" >> sources.txt
)

rem --release 17: hasil kompilasi tetap kompatibel dengan JDK 17 sampai JDK terbaru.
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1

mkdir out\com\kelompok3\rentalcamping\resources
copy /Y src\com\kelompok3\rentalcamping\resources\*.png out\com\kelompok3\rentalcamping\resources\
if errorlevel 1 exit /b 1

javadoc -encoding UTF-8 -charset UTF-8 -quiet -Xdoclint:none -d docs\javadoc @sources.txt
if errorlevel 1 exit /b 1

echo Build selesai. Jalankan dengan: run.bat
endlocal

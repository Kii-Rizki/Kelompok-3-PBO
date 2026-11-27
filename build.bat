@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo javac tidak ditemukan. Pasang JDK 17 atau lebih baru dan pastikan ada di PATH.
  exit /b 1
)

if exist out rmdir /s /q out
if exist docs\javadoc rmdir /s /q docs\javadoc
mkdir out
mkdir docs\javadoc

del /q sources.txt 2>nul
for /r "src" %%f in (*.java) do echo "%%f" >> sources.txt

javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1

mkdir out\com\kelompok3\rentalcamping\resources
copy /Y src\com\kelompok3\rentalcamping\resources\*.png out\com\kelompok3\rentalcamping\resources\
if errorlevel 1 exit /b 1

javadoc -encoding UTF-8 -charset UTF-8 -quiet -Xdoclint:none -d docs\javadoc @sources.txt
if errorlevel 1 exit /b 1

echo Build selesai. Jalankan dengan: run.bat
endlocal

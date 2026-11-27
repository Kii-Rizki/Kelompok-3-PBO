@echo off
setlocal
cd /d "%~dp0"

if not exist "out\com\kelompok3\rentalcamping\main\Main.class" (
  echo Belum terkompilasi. Jalankan build.bat terlebih dahulu.
  exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
  echo java tidak ditemukan. Pasang JDK 17 atau lebih baru dan pastikan ada di PATH.
  exit /b 1
)

rem Di Windows tidak perlu _JAVA_AWT_WM_NONREPARENTING (itu khusus compositor Linux).
java -cp out com.kelompok3.rentalcamping.main.Main
endlocal

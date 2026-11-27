@echo off
REM ==== Jalankan TiketHub (double-click file ini) ====
cd /d "%~dp0"

REM Compile ulang hanya jika folder "out" belum ada.
REM Kalau habis mengubah kode, hapus folder "out" atau jalankan: run.bat build
if not exist "out\tikethub\Main.class" goto build
if /i "%1"=="build" goto build
goto jalan

:build
echo Meng-compile source code...
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -nowarn -d out -cp "lib/*" @sources.txt
del sources.txt
if errorlevel 1 (
    echo.
    echo Compile GAGAL. Lihat pesan error di atas.
    pause
    exit /b 1
)

:jalan
echo Menjalankan TiketHub... (pastikan MySQL di XAMPP sudah Start)
start "" javaw -cp "out;lib/*" tikethub.Main

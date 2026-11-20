@echo off
setlocal
cd /d "%~dp0"

REM ============================================================
REM  Build manual (Ant/javac) untuk proyek I-HSSE.
REM  Semua dependency (JDBC + Hibernate) ada di folder lib\.
REM  Untuk build berbasis Maven, gunakan: mvn package
REM ============================================================

if not exist "lib\mysql-connector-j-8.3.0.jar" (
    echo [GAGAL] Driver JDBC tidak ditemukan di folder lib.
    pause
    exit /b 1
)

if not exist "lib\hibernate-core-6.2.13.Final.jar" (
    echo [GAGAL] Library Hibernate belum ada di folder lib.
    echo Jalankan sekali: mvn package
    echo atau unduh dependency Hibernate ke folder lib.
    pause
    exit /b 1
)

if not exist build\classes mkdir build\classes
if exist sources.txt del sources.txt
dir /s /b src\*.java > sources.txt

echo Mengompilasi aplikasi (JDBC + Hibernate)...
javac --release 11 -encoding UTF-8 -cp "lib\*" -d build\classes @sources.txt
if errorlevel 1 (
    echo.
    echo Kompilasi gagal.
    pause
    exit /b 1
)

echo Menjalankan GUI I-HSSE...
java -cp "build\classes;lib\*" ihsse.gui.GuiMain
endlocal

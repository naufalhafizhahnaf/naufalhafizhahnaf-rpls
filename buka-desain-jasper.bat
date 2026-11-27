@echo off
setlocal
REM Buka template Jasper di Jaspersoft Studio (frame Design).
REM Pemakaian: buka-desain-jasper.bat [path\ke\file.jrxml]
REM Tanpa argumen, membuka VisitorPass.jrxml.

set "STUDIO=C:\Users\Admin\Downloads\jasper-setup\Jaspersoft Studio 7.0.0\jaspersoftstudio\Jaspersoft Studio.exe"
set "FILE=%~1"
if "%FILE%"=="" set "FILE=%~dp0src\ihsse\report\templates\VisitorPass.jrxml"

if not exist "%STUDIO%" (
    echo [GAGAL] Jaspersoft Studio tidak ditemukan:
    echo   %STUDIO%
    pause
    exit /b 1
)
if not exist "%FILE%" (
    echo [GAGAL] File template tidak ditemukan:
    echo   %FILE%
    pause
    exit /b 1
)

start "" "%STUDIO%" "%FILE%"
endlocal

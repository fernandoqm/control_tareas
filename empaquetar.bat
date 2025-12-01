@echo off
echo ==========================================
echo      EMPAQUETANDO PROYECTO
echo ==========================================

set DEST=Entregable

if exist "%DEST%" (
    echo Limpiando carpeta anterior...
    rmdir /s /q "%DEST%"
)

mkdir "%DEST%"
mkdir "%DEST%\src"
mkdir "%DEST%\lib"

echo Copiando archivos fuente...
xcopy /s /e /y "src" "%DEST%\src"
xcopy /s /e /y "lib" "%DEST%\lib"

echo Copiando archivos del sistema...
copy /y "index.html" "%DEST%\"
copy /y "styles.css" "%DEST%\"
copy /y "logo.png" "%DEST%\"
copy /y "fondo_proyecto.png" "%DEST%\"
copy /y "run.bat" "%DEST%\"
copy /y "LEEME.txt" "%DEST%\"

echo.
echo ==========================================
echo      PROYECTO EMPAQUETADO CON EXITO
echo ==========================================
echo.
echo La carpeta "%DEST%" esta lista para ser comprimida y enviada.
echo.
pause

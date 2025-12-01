@echo off
echo Compilando...
javac -d bin -cp "lib/*" src/com/proyectofinal/dominio/*.java src/com/proyectofinal/repositorio/*.java src/com/proyectofinal/infraestructura/*.java src/com/proyectofinal/servicio/*.java src/com/proyectofinal/api/*.java src/com/proyectofinal/Main.java

if %errorlevel% neq 0 (
    echo Error de compilacion.
    pause
    exit /b %errorlevel%
)

echo Ejecutando...
java -cp "bin;lib/*" com.proyectofinal.Main

echo.
echo ========================================================
echo        PROYECTO FINAL DEL CURSO DE JAVA
echo          Autor: Fernando Quesada Mora
echo           Curso: Programación en java
echo ========================================================
echo.
pause

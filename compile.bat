@echo off
echo ========================================
echo JWT Books Client - Compilacion
echo ========================================

REM Verificar si Java esta instalado
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe" -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java no esta instalado o no esta en la ruta especificada
    echo.
    echo Verifica que Java este en: C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe
    echo O instala Java 17+ desde: https://adoptium.net/
    echo.
    pause
    exit /b 1
)

echo Java encontrado. Compilando...
cd src
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\javac.exe" JwtBooksClient.java

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo Compilacion exitosa!
    echo Archivo generado: src\JwtBooksClient.class
    echo.
    echo Para ejecutar:
    echo   java JwtBooksClient
    echo   O ejecuta run.bat
    echo ========================================
) else (
    echo.
    echo ========================================
    echo ERROR en la compilacion
    echo ========================================
)

pause




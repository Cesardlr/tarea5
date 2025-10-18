@echo off
echo ========================================
echo JWT Books Client - Ejecucion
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

REM Verificar si el archivo compilado existe
if not exist "src\JwtBooksClient.class" (
    echo ERROR: Archivo JwtBooksClient.class no encontrado
    echo.
    echo Ejecuta primero: compile.bat
    echo.
    pause
    exit /b 1
)

echo Iniciando JWT Books Client...
cd src
"C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot\bin\java.exe" JwtBooksClient

if %errorlevel% neq 0 (
    echo.
    echo ========================================
    echo ERROR en la ejecucion
    echo ========================================
    pause
)




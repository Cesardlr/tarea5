#!/bin/bash

echo "========================================"
echo "JWT Books Client - Ejecucion"
echo "========================================"

# Verificar si Java esta instalado
if ! command -v java &> /dev/null; then
    echo "ERROR: Java no esta instalado o no esta en el PATH"
    echo ""
    echo "Para instalar Java 17+:"
    echo "1. Ubuntu/Debian: sudo apt install openjdk-17-jdk"
    echo "2. macOS: brew install openjdk@17"
    echo "3. O descarga desde: https://adoptium.net/"
    echo ""
    exit 1
fi

# Verificar si el archivo compilado existe
if [ ! -f "src/JwtBooksClient.class" ]; then
    echo "ERROR: Archivo JwtBooksClient.class no encontrado"
    echo ""
    echo "Ejecuta primero: ./compile.sh"
    echo ""
    exit 1
fi

echo "Iniciando JWT Books Client..."
cd src
java JwtBooksClient

if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "ERROR en la ejecucion"
    echo "========================================"
fi




#!/bin/bash

echo "========================================"
echo "JWT Books Client - Compilacion"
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

echo "Java encontrado. Compilando..."
cd src
javac JwtBooksClient.java

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "Compilacion exitosa!"
    echo "Archivo generado: src/JwtBooksClient.class"
    echo ""
    echo "Para ejecutar:"
    echo "  java JwtBooksClient"
    echo "  O ejecuta ./run.sh"
    echo "========================================"
else
    echo ""
    echo "========================================"
    echo "ERROR en la compilacion"
    echo "========================================"
fi




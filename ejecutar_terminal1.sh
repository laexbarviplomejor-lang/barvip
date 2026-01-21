#!/bin/bash

echo "=============================================="
echo "  COMPILACIÓN Y PRUEBA - TERMINAL 1"
echo "=============================================="
echo ""

echo "[1/4] Limpiando proyecto..."
mvn clean -q

echo "[2/4] Compilando..."
mvn compile -q

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ ERROR: No se pudo compilar"
    exit 1
fi

echo "✅ Compilación exitosa"
echo ""

echo "[3/4] Verificando archivos..."
if [ -f "target/classes/fxml/ventas/terminal1/terminal1.fxml" ]; then
    echo "✅ FXML copiado correctamente"
else
    echo "❌ FXML no encontrado"
    exit 1
fi

echo ""
echo "[4/4] Ejecutando Terminal 1..."
echo ""
echo "╔════════════════════════════════════════════════╗"
echo "║  🖥️  TERMINAL 1 INICIANDO...                   ║"
echo "╚════════════════════════════════════════════════╝"
echo ""

mvn exec:java -Dexec.mainClass="com.barvip.ventas.TestTerminal1"

echo ""
echo "Terminal 1 cerrado"

#!/usr/bin/env bash
# ====================================================================
# SLRMS - Start Application Script
# ====================================================================

set -e

# Resolve project directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${PROJECT_DIR}"

echo "===================================================================="
echo " Starting Secure Land Record Management System (SLRMS)"
echo "===================================================================="

# Check if port 8080 is already in use
EXISTING_PID=$(lsof -ti :8080 2>/dev/null || true)
if [ -n "${EXISTING_PID}" ]; then
    echo "⚠️  Port 8080 is currently occupied by PID ${EXISTING_PID}."
    echo "Stopping existing process on port 8080..."
    kill -9 ${EXISTING_PID} 2>/dev/null || true
    sleep 1
    echo "✅ Port 8080 freed."
fi

# Check if JAR exists, build if missing
JAR_FILE="target/secure-land-record-management-system-1.0.0.jar"
if [ ! -f "${JAR_FILE}" ]; then
    echo "Package not found. Building application JAR..."
    ./mvnw clean package -DskipTests
fi

echo ""
echo "🚀 Launching SLRMS application..."
echo "📍 URL:     http://localhost:8080"
echo "👤 Admin:   admin / Password@123"
echo "===================================================================="
echo ""

exec java -jar "${JAR_FILE}"

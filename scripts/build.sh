#!/usr/bin/env bash
# ====================================================================
# SLRMS - Build Application Script
# ====================================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${PROJECT_DIR}"

echo "===================================================================="
echo " Building Secure Land Record Management System (SLRMS)"
echo "===================================================================="

./mvnw clean package "$@"

echo ""
echo "✅ Build completed successfully!"
echo "📦 Executable JAR: target/secure-land-record-management-system-1.0.0.jar"
echo "===================================================================="

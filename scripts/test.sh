#!/usr/bin/env bash
# ====================================================================
# SLRMS - Run Automated Test Suite
# ====================================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${PROJECT_DIR}"

echo "===================================================================="
echo " Running Automated Unit, Security & Integration Tests"
echo " Profile: test (H2 in-memory database)"
echo "===================================================================="

./mvnw test -Dspring.profiles.active=test "$@"

echo ""
echo "✅ All automated test suites passed successfully!"
echo "===================================================================="

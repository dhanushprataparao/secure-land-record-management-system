#!/usr/bin/env bash
# ====================================================================
# SLRMS - Stop Application Script
# ====================================================================

echo "Checking for running SLRMS processes on port 8080..."

PIDS=$(lsof -ti :8080 2>/dev/null || true)

if [ -z "${PIDS}" ]; then
    echo "ℹ️  No application is currently running on port 8080."
else
    echo "Stopping process(es): ${PIDS}..."
    kill -9 ${PIDS} 2>/dev/null || true
    sleep 1
    echo "✅ SLRMS application stopped successfully."
fi

#!/usr/bin/env bash
# ====================================================================
# SLRMS - MySQL Database Setup Script
# ====================================================================

set -e

MYSQL_USER="${MYSQL_ROOT_USER:-root}"
echo "Setting up MySQL database 'slrms_db' and user 'slrms_user'..."
echo "Enter MySQL ${MYSQL_USER} password when prompted:"

mysql -u "${MYSQL_USER}" -p <<EOF
CREATE DATABASE IF NOT EXISTS slrms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'slrms_user'@'localhost' IDENTIFIED BY 'slrms_password';
GRANT ALL PRIVILEGES ON slrms_db.* TO 'slrms_user'@'localhost';
FLUSH PRIVILEGES;
EOF

echo "✅ Database 'slrms_db' and user 'slrms_user' configured successfully!"

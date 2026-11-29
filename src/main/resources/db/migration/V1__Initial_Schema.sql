-- ====================================================================
-- SLRMS - Secure Land Record Management System
-- V1__Initial_Schema.sql
-- 
-- Phase 1: Create an initial placeholder table to verify
-- Flyway migration works. Full schema is added in Phase 2.
-- ====================================================================

-- This table will be expanded in V2 migration (Phase 2)
CREATE TABLE IF NOT EXISTS app_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(500),
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert initial application metadata
INSERT INTO app_settings (setting_key, setting_value, description) VALUES
('app.version', '1.0.0', 'Application version'),
('app.name', 'SLRMS', 'Application name'),
('app.initialized', 'true', 'Whether initial setup has been completed');

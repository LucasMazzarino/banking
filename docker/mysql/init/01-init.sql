-- Initialize database for banking application
-- This script runs when the MySQL container starts for the first time

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS `banking` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Use the database
USE `banking`;

-- Create user for application (optional, since we're using root)
-- CREATE USER IF NOT EXISTS 'appuser'@'%' IDENTIFIED BY 'apppassword';
-- GRANT ALL PRIVILEGES ON `banking`.* TO 'appuser'@'%';
-- FLUSH PRIVILEGES;

-- Set timezone
SET time_zone = '+00:00';

-- Show database info
SELECT 'Database banking initialized successfully' AS status; 
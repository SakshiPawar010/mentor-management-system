-- =============================================
-- Admin User Setup Script
-- Run this once after database initialization
-- Password: admin123 (BCrypt encoded)
-- =============================================

INSERT INTO user_db.users (username, password, email, full_name, role)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8RDkfFCMVmxhwDRgmG', 'admin@mentorapp.com', 'System Admin', 'ADMIN');

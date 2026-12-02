-- Run this SQL script in MySQL to create all databases
CREATE DATABASE user_db;
CREATE DATABASE student_db;
CREATE DATABASE mentor_db;
CREATE DATABASE session_db;
CREATE DATABASE feedback_db;
CREATE DATABASE rating_db;
CREATE DATABASE session_notes_db;

-- Create MySQL user (optional)
CREATE USER 'mentor_user'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON *.* TO 'mentor_user'@'localhost';
FLUSH PRIVILEGES;
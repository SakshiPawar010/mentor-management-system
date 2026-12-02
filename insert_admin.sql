DELETE FROM user_db.users WHERE username='admin';
INSERT INTO user_db.users (username, password, email, full_name, role) VALUES ('admin', '$2a$10$slYQmyNdgTY18LGvgxPwHOSvfnB6oqUser1BCryptHashXXXXXXXXX', 'admin@mentorapp.com', 'System Admin', 'ADMIN');

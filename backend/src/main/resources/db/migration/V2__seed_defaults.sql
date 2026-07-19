INSERT INTO users (username, email, password, full_name, active)
SELECT 'admin', 'admin@cashew.local', '$2a$10$R2aYI4RjYVQ8AeVpYQk2te3z6P0jQ5f2NGhAh6xJqW/yvNQfXxQSi', 'System Admin', TRUE
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO cashew_types (user_id, name, description, is_default)
SELECT NULL, 'W180', 'White Whole 180', TRUE
WHERE NOT EXISTS (SELECT 1 FROM cashew_types WHERE user_id IS NULL AND name = 'W180');

INSERT INTO cashew_types (user_id, name, description, is_default)
SELECT NULL, 'W240', 'White Whole 240', TRUE
WHERE NOT EXISTS (SELECT 1 FROM cashew_types WHERE user_id IS NULL AND name = 'W240');

INSERT INTO cashew_types (user_id, name, description, is_default)
SELECT NULL, 'W320', 'White Whole 320', TRUE
WHERE NOT EXISTS (SELECT 1 FROM cashew_types WHERE user_id IS NULL AND name = 'W320');

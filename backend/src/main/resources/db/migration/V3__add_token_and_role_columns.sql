ALTER TABLE users
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER',
    ADD COLUMN access_token VARCHAR(500),
    ADD COLUMN refresh_token VARCHAR(500),
    ADD COLUMN client_updated_at TIMESTAMP;

-- Optional indexes for lookups and quick validation
CREATE INDEX IF NOT EXISTS idx_users_refresh_token ON users(refresh_token);

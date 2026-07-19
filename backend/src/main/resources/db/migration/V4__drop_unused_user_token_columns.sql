-- Tokens live in Redis (TokenService); these columns were never read or written.
-- Drop the leftover index first, then the unused columns.
DROP INDEX IF EXISTS idx_users_refresh_token;

ALTER TABLE users
    DROP COLUMN IF EXISTS access_token,
    DROP COLUMN IF EXISTS refresh_token,
    DROP COLUMN IF EXISTS client_updated_at;

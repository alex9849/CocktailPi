-- Login tokens contain the key and are only valid while it matches (see JwtUtils.getUserFromJwtToken)
ALTER TABLE users ADD COLUMN session_key TEXT;
UPDATE users SET session_key = lower(hex(randomblob(16)));

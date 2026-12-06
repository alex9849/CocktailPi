-- Restriction levels below the default level, most permissive first by position (1 = most permissive).
-- NULL on a user is the default level (everything allowed), NULL on an ingredient means no restriction.
CREATE TABLE ingredient_restriction_level (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL COLLATE NOCASE UNIQUE CHECK (length(trim(name)) BETWEEN 1 AND 40),
    position INTEGER NOT NULL CHECK (position > 0)
);
-- The highest level, its users may use every ingredient. The level Public (no level, NULL) has no row.
INSERT INTO ingredient_restriction_level (name, position) VALUES ('Full access', 2147483647);
-- Deleting a level puts its users and ingredients back to the default level.
ALTER TABLE users ADD COLUMN restriction_level_id INTEGER REFERENCES ingredient_restriction_level(id) ON DELETE SET NULL;
ALTER TABLE ingredients ADD COLUMN restriction_level_id INTEGER REFERENCES ingredient_restriction_level(id) ON DELETE SET NULL;

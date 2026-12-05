-- NULL represents the permanent Unrestricted option. Custom tiers are ordered from low to high.
CREATE TABLE ingredient_access (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL COLLATE NOCASE UNIQUE CHECK (length(trim(name)) BETWEEN 1 AND 40),
    position INTEGER NOT NULL CHECK (position > 0)
);
ALTER TABLE users ADD COLUMN ingredient_access_id INTEGER REFERENCES ingredient_access(id) ON DELETE RESTRICT;
ALTER TABLE ingredients ADD COLUMN ingredient_access_id INTEGER REFERENCES ingredient_access(id) ON DELETE RESTRICT;
CREATE INDEX users_ingredient_access_idx ON users(ingredient_access_id);
CREATE INDEX ingredients_ingredient_access_idx ON ingredients(ingredient_access_id);

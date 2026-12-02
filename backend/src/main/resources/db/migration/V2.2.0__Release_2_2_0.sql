-- All database changes of release 2.2.0

-- ---- Session key: login tokens contain the key and are only valid while it matches (see JwtUtils.getUserFromJwtToken)
ALTER TABLE users ADD COLUMN session_key TEXT;
UPDATE users SET session_key = lower(hex(randomblob(16)));

-- ---- Order history: ingredient_id is set instead of recipe_id for single ingredient orders.
-- The history outlives recipes and ingredients.
CREATE TABLE order_history
(
    id                INTEGER NOT NULL,
    user_id           INTEGER REFERENCES users ON DELETE SET NULL,
    recipe_id         INTEGER REFERENCES recipes ON DELETE SET NULL,
    ingredient_id     INTEGER REFERENCES ingredients ON DELETE SET NULL,
    recipe_name       TEXT    NOT NULL,
    glass_id          INTEGER REFERENCES glasses ON DELETE SET NULL,
    amount_ordered_ml INTEGER NOT NULL,
    boost             INTEGER NOT NULL,
    state             TEXT    NOT NULL,
    ordered_at        INTEGER NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX order_history_ordered_at ON order_history (ordered_at);

-- The customisations and ingredient group replacements chosen in the order dialog.
-- Names are stored, so that the history stays readable after ingredients got renamed or deleted.
CREATE TABLE order_history_additional_ingredients
(
    order_id        INTEGER NOT NULL REFERENCES order_history ON DELETE CASCADE,
    ingredient_id   INTEGER REFERENCES ingredients ON DELETE SET NULL,
    ingredient_name TEXT    NOT NULL,
    amount          INTEGER NOT NULL
);

CREATE INDEX order_history_additional_ingredients_order_id ON order_history_additional_ingredients (order_id);

-- Orders are only placed if every ingredient group got replaced
CREATE TABLE order_history_group_replacements
(
    order_id              INTEGER NOT NULL REFERENCES order_history ON DELETE CASCADE,
    ingredient_group_id   INTEGER REFERENCES ingredients ON DELETE SET NULL,
    ingredient_group_name TEXT    NOT NULL,
    ingredient_id         INTEGER REFERENCES ingredients ON DELETE SET NULL,
    ingredient_name       TEXT    NOT NULL
);

CREATE INDEX order_history_group_replacements_order_id ON order_history_group_replacements (order_id);

-- ---- Consumption statistics: what an order really dispensed (by pump or by hand), in the unit of the ingredient
CREATE TABLE order_history_ingredients
(
    order_id      INTEGER NOT NULL REFERENCES order_history ON DELETE CASCADE,
    ingredient_id INTEGER NOT NULL REFERENCES ingredients ON DELETE CASCADE,
    amount        INTEGER NOT NULL,
    PRIMARY KEY (order_id, ingredient_id)
);

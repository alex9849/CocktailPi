-- Orders that guests configured (e.g. on their phone) and start later at the machine.
-- ingredient_id is set instead of recipe_id for single ingredient orders. The ids are the short numbers shown.
CREATE TABLE order_queue
(
    id                  INTEGER NOT NULL,
    user_id             INTEGER NOT NULL REFERENCES users ON DELETE CASCADE,
    name                TEXT    NOT NULL,
    recipe_id           INTEGER REFERENCES recipes ON DELETE CASCADE,
    ingredient_id       INTEGER REFERENCES ingredients ON DELETE CASCADE,
    glass_id            INTEGER REFERENCES glasses ON DELETE SET NULL,
    -- OrderHistoryEntry.OrderConfiguration as JSON
    order_configuration TEXT    NOT NULL,
    queued_at           INTEGER NOT NULL,
    PRIMARY KEY (id)
);

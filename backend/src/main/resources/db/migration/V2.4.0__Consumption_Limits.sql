CREATE TABLE user_consumption_limit (
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    ingredient_id INTEGER NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
    period TEXT NOT NULL CHECK (period IN ('DAILY', 'WEEKLY', 'MONTHLY')),
    amount_ml INTEGER NOT NULL CHECK (amount_ml > 0),
    PRIMARY KEY (user_id, ingredient_id, period)
);
-- An interrupted order is conservatively charged its requested amount until the period expires.
CREATE TABLE consumption_reservation (
    token TEXT NOT NULL,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    ingredient_id INTEGER NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
    ordered_at INTEGER NOT NULL,
    amount_ml INTEGER NOT NULL CHECK (amount_ml > 0),
    PRIMARY KEY (token, ingredient_id)
);
CREATE INDEX consumption_reservation_user_time ON consumption_reservation(user_id, ordered_at);
CREATE INDEX order_history_user_time ON order_history(user_id, ordered_at);

-- What an order really dispensed (by pump or by hand), in the unit of the ingredient
CREATE TABLE order_history_ingredients
(
    order_id      INTEGER NOT NULL REFERENCES order_history ON DELETE CASCADE,
    ingredient_id INTEGER NOT NULL REFERENCES ingredients ON DELETE CASCADE,
    amount        INTEGER NOT NULL,
    PRIMARY KEY (order_id, ingredient_id)
);

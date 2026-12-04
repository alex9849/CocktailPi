-- recipes sorted by how often they were ordered count the orders per recipe
CREATE INDEX order_history_recipe_id ON order_history (recipe_id);

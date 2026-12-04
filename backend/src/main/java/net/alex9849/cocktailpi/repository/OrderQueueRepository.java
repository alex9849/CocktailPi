package net.alex9849.cocktailpi.repository;

import jakarta.annotation.PostConstruct;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.alex9849.cocktailpi.repository.DbUtils.getLongOrNull;

@Component
public class OrderQueueRepository extends JdbcDaoSupport {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JsonMapper jsonMapper;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    public OrderQueueEntry create(OrderQueueEntry entry) {
        return getJdbcTemplate().execute((ConnectionCallback<OrderQueueEntry>) con -> {
            PreparedStatement pstmt = con.prepareStatement("INSERT INTO order_queue (user_id, name, recipe_id, " +
                    "ingredient_id, glass_id, order_configuration, queued_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            pstmt.setLong(1, entry.getUserId());
            pstmt.setString(2, entry.getName());
            pstmt.setObject(3, entry.getRecipeId());
            pstmt.setObject(4, entry.getIngredientId());
            pstmt.setObject(5, entry.getGlassId());
            pstmt.setString(6, jsonMapper.writeValueAsString(entry.getOrderConfiguration()));
            pstmt.setLong(7, entry.getQueuedAt());
            pstmt.execute();
            ResultSet rs = pstmt.getGeneratedKeys();
            rs.next();
            entry.setId(rs.getLong(1));
            return entry;
        });
    }

    /** Oldest first */
    public List<OrderQueueEntry> findAll() {
        return getJdbcTemplate().execute((ConnectionCallback<List<OrderQueueEntry>>) con -> {
            ResultSet rs = con.prepareStatement("SELECT q.*, coalesce(r.name, i.name) AS recipe_name FROM order_queue q " +
                    "LEFT JOIN recipes r ON r.id = q.recipe_id LEFT JOIN ingredients i ON i.id = q.ingredient_id " +
                    "ORDER BY q.queued_at, q.id").executeQuery();
            List<OrderQueueEntry> entries = new ArrayList<>();
            while (rs.next()) {
                OrderQueueEntry entry = new OrderQueueEntry();
                entry.setId(rs.getLong("id"));
                entry.setUserId(rs.getLong("user_id"));
                entry.setName(rs.getString("name"));
                entry.setRecipeId(getLongOrNull(rs, "recipe_id"));
                entry.setIngredientId(getLongOrNull(rs, "ingredient_id"));
                entry.setRecipeName(rs.getString("recipe_name"));
                entry.setGlassId(getLongOrNull(rs, "glass_id"));
                entry.setOrderConfiguration(jsonMapper.readValue(rs.getString("order_configuration"),
                        OrderHistoryEntry.OrderConfiguration.class));
                entry.setQueuedAt(rs.getLong("queued_at"));
                entries.add(entry);
            }
            return entries;
        });
    }

    public Optional<OrderQueueEntry> findById(long id) {
        return findAll().stream().filter(x -> x.getId() == id).findFirst();
    }

    public boolean delete(long id) {
        return getJdbcTemplate().update("DELETE FROM order_queue WHERE id = ?", id) > 0;
    }
}

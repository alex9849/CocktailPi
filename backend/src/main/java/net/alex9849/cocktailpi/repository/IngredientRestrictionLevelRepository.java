package net.alex9849.cocktailpi.repository;

import jakarta.annotation.PostConstruct;
import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class IngredientRestrictionLevelRepository extends JdbcDaoSupport {
    @Autowired
    private DataSource dataSource;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    public IngredientRestrictionLevel create(IngredientRestrictionLevel level) {
        return getJdbcTemplate().execute((ConnectionCallback<IngredientRestrictionLevel>) con -> {
            PreparedStatement pstmt = con.prepareStatement("INSERT INTO ingredient_restriction_level (name, position) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, level.getName());
            pstmt.setInt(2, level.getPosition());
            pstmt.execute();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                level.setId(rs.getLong(1));
                return level;
            }
            throw new IllegalStateException("Error saving ingredient restriction level");
        });
    }

    /**
     * Ordered by position, starting with the users and ingredients without a level (id null, position 0).
     * IS compares NULL as well: that entry counts the users and ingredients without a level.
     */
    public List<IngredientRestrictionLevel> findAll() {
        return getJdbcTemplate().execute((ConnectionCallback<List<IngredientRestrictionLevel>>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT irl.*, " +
                    "(SELECT count(*) FROM users u WHERE u.restriction_level_id IS irl.id) AS nr_users, " +
                    "(SELECT count(*) FROM ingredients i WHERE i.dtype != 'IngredientGroup' AND i.restriction_level_id IS irl.id) AS nr_ingredients " +
                    "FROM (SELECT NULL AS id, NULL AS name, 0 AS position " +
                    "UNION ALL SELECT id, name, position FROM ingredient_restriction_level) irl ORDER BY irl.position ASC");
            ResultSet rs = pstmt.executeQuery();
            List<IngredientRestrictionLevel> result = new ArrayList<>();
            while (rs.next()) {
                result.add(parseRs(rs));
            }
            return result;
        });
    }

    public Optional<IngredientRestrictionLevel> findById(long id) {
        return findAll().stream().filter(level -> Objects.equals(level.getId(), id)).findFirst();
    }

    public Optional<IngredientRestrictionLevel> findByNameIgnoringCase(String name) {
        return findAll().stream().filter(level -> name.equalsIgnoreCase(level.getName())).findFirst();
    }

    public boolean update(IngredientRestrictionLevel level) {
        return getJdbcTemplate().execute((ConnectionCallback<Boolean>) con -> {
            PreparedStatement pstmt = con.prepareStatement("UPDATE ingredient_restriction_level SET name = ?, position = ? WHERE id = ?");
            pstmt.setString(1, level.getName());
            pstmt.setInt(2, level.getPosition());
            pstmt.setLong(3, level.getId());
            return pstmt.executeUpdate() != 0;
        });
    }

    /**
     * Moves the users and ingredients of a level to another one.
     * @param toLevelId null: no level (users without restriction, ingredients available to everyone)
     */
    public void moveUsersAndIngredients(long fromLevelId, Long toLevelId) {
        getJdbcTemplate().execute((ConnectionCallback<Void>) con -> {
            for (String table : List.of("users", "ingredients")) {
                PreparedStatement pstmt = con.prepareStatement("UPDATE " + table + " SET restriction_level_id = ? WHERE restriction_level_id = ?");
                if (toLevelId != null) {
                    pstmt.setLong(1, toLevelId);
                } else {
                    pstmt.setNull(1, Types.BIGINT);
                }
                pstmt.setLong(2, fromLevelId);
                pstmt.executeUpdate();
            }
            return null;
        });
    }

    public boolean delete(long id) {
        return getJdbcTemplate().execute((ConnectionCallback<Boolean>) con -> {
            PreparedStatement pstmt = con.prepareStatement("DELETE FROM ingredient_restriction_level WHERE id = ?");
            pstmt.setLong(1, id);
            return pstmt.executeUpdate() != 0;
        });
    }

    private IngredientRestrictionLevel parseRs(ResultSet rs) throws SQLException {
        IngredientRestrictionLevel level = new IngredientRestrictionLevel();
        level.setId(rs.getLong("id"));
        if (rs.wasNull()) {
            level.setId(null);
        }
        level.setName(rs.getString("name"));
        level.setPosition(rs.getInt("position"));
        level.setNrUsers(rs.getInt("nr_users"));
        level.setNrIngredients(rs.getInt("nr_ingredients"));
        return level;
    }
}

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

    /** Ordered by position: the least restricted level first. */
    public List<IngredientRestrictionLevel> findAll() {
        return getJdbcTemplate().execute((ConnectionCallback<List<IngredientRestrictionLevel>>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT * FROM ingredient_restriction_level ORDER BY position ASC");
            ResultSet rs = pstmt.executeQuery();
            List<IngredientRestrictionLevel> result = new ArrayList<>();
            while (rs.next()) {
                result.add(parseRs(rs));
            }
            return result;
        });
    }

    public Optional<IngredientRestrictionLevel> findById(long id) {
        return getJdbcTemplate().execute((ConnectionCallback<Optional<IngredientRestrictionLevel>>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT * FROM ingredient_restriction_level WHERE id = ?");
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(parseRs(rs));
            }
            return Optional.empty();
        });
    }

    public Optional<IngredientRestrictionLevel> findByNameIgnoringCase(String name) {
        return getJdbcTemplate().execute((ConnectionCallback<Optional<IngredientRestrictionLevel>>) con -> {
            PreparedStatement pstmt = con.prepareStatement("SELECT * FROM ingredient_restriction_level WHERE lower(name) = lower(?)");
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(parseRs(rs));
            }
            return Optional.empty();
        });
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
        level.setName(rs.getString("name"));
        level.setPosition(rs.getInt("position"));
        return level;
    }
}

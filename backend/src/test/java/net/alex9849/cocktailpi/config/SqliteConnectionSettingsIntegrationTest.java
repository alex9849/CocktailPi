package net.alex9849.cocktailpi.config;

import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The integration tests override the datasource URL without any parameters. The SQLite settings must still apply,
 * otherwise deletes are not cascaded (e.g. production steps of deleted recipes stay in the database).
 */
@IntegrationTest
class SqliteConnectionSettingsIntegrationTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void sqliteSettingsApplyAlthoughTheUrlHasNoParameters() {
        assertThat(jdbcTemplate.queryForObject("PRAGMA foreign_keys", Integer.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("PRAGMA busy_timeout", Integer.class)).isEqualTo(10000);
        assertThat(jdbcTemplate.queryForObject("PRAGMA journal_mode", String.class)).isEqualToIgnoringCase("wal");
    }
}

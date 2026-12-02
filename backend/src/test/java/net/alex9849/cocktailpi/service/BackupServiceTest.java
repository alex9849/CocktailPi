package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IntegrationTest
class BackupServiceTest {
    @Autowired
    private BackupService backupService;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private Flyway flyway;

    @TempDir
    Path dir;

    @Test
    void backupCanBeUploadedForRestore() throws Exception {
        Path backup = backupService.createBackup();
        try (InputStream in = Files.newInputStream(backup)) {
            Map<String, Long> counts = backupService.uploadRestore(in);
            assertThat(counts).containsEntry("users", jdbcTemplate.queryForObject("SELECT count(*) FROM users", Long.class))
                    .containsEntry("recipes", jdbcTemplate.queryForObject("SELECT count(*) FROM recipes", Long.class));
        } finally {
            Files.delete(backup);
        }
    }

    @Test
    void otherFilesAreRejected() {
        assertThatThrownBy(() -> backupService.uploadRestore(new ByteArrayInputStream("no database".getBytes())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("This file isn't a CocktailPi backup.");
    }

    @Test
    void backupsOfNewerVersionsAreRejected() throws Exception {
        Path backup = backupService.createBackup();
        try (Connection con = DriverManager.getConnection("jdbc:sqlite:" + backup)) {
            con.createStatement().execute("UPDATE flyway_schema_history SET version = '999' WHERE installed_rank = "
                    + "(SELECT max(installed_rank) FROM flyway_schema_history)");
        }
        MigrationVersion current = flyway.info().current().getVersion();
        assertThatThrownBy(() -> BackupService.inspect(backup, current))
                .hasMessageContaining("newer CocktailPi version");
        Files.delete(backup);
    }

    @Test
    void stagedBackupIsSwappedInAndRolledBackIfTheStartFails() throws Exception {
        Path db = dir.resolve("data.db");
        Files.writeString(db, "old");
        Files.writeString(dir.resolve("data.db-wal"), "old wal");
        Files.writeString(dir.resolve("data.db.restore"), "backup");

        assertThat(BackupService.applyStagedRestore(db)).isTrue();
        assertThat(Files.readString(db)).isEqualTo("backup");
        assertThat(dir.resolve("data.db-wal")).doesNotExist();
        assertThat(dir.resolve("data.db.restore")).doesNotExist();
        assertThat(BackupService.applyStagedRestore(db)).isFalse();

        BackupService.rollbackRestore(db);
        assertThat(Files.readString(db)).isEqualTo("old");
        assertThat(Files.readString(dir.resolve("data.db-wal"))).isEqualTo("old wal");
        assertThat(Files.readString(dir.resolve("data.db.restore-failed"))).isEqualTo("backup");
    }
}

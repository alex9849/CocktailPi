package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.service.pumps.PumpLockService;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.context.event.SpringApplicationEvent;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Backup and restore of the whole SQLite database. A restore is staged next to the database and CocktailPi exits
 * with {@link #RESTART_EXIT_CODE}; systemd starts it again and {@link RestoreOnStartup} swaps the backup in.
 */
@Service
public class BackupService {
    public static final int RESTART_EXIT_CODE = 75;
    private static final Logger logger = LoggerFactory.getLogger(BackupService.class);
    private static final String UPLOAD = ".restore-upload";
    private static final String STAGED = ".restore";
    private static final String BEFORE_RESTORE = ".before-restore";
    private static final String RESTORE_FAILED = ".restore-failed";

    private final Path database;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    @Autowired
    private PumpLockService pumpLockService;

    @Autowired
    private ConfigurableApplicationContext context;

    @Value("${alex9849.app.demoMode}")
    private boolean isDemoMode;

    public BackupService(DataSourceProperties dataSourceProperties) {
        this.database = databaseFile(dataSourceProperties.getUrl());
    }

    /** A consistent snapshot of the database in a temporary file, which the caller deletes. */
    public Path createBackup() throws IOException, SQLException {
        failIfDemoMode();
        Path snapshot = Files.createTempFile("cocktailpi-backup", ".db");
        try (Connection con = dataSource.getConnection()) {
            // VACUUM can't run in a transaction
            con.setAutoCommit(true);
            PreparedStatement stmt = con.prepareStatement("VACUUM INTO ?");
            stmt.setString(1, snapshot.toString());
            stmt.execute();
        } catch (SQLException e) {
            Files.delete(snapshot);
            throw e;
        }
        return snapshot;
    }

    /** Keeps an uploaded backup until {@link #confirmRestore()} if it can be restored and returns its content. */
    public synchronized Map<String, Long> uploadRestore(InputStream in) throws IOException {
        failIfDemoMode();
        Path upload = sibling(database, UPLOAD);
        Files.copy(in, upload, StandardCopyOption.REPLACE_EXISTING);
        try {
            return inspect(upload, flyway.info().current().getVersion());
        } catch (RuntimeException e) {
            Files.delete(upload);
            throw e;
        }
    }

    /** Counts the content of a backup, if it's an intact CocktailPi database that isn't newer than this version. */
    static Map<String, Long> inspect(Path backup, MigrationVersion currentVersion) {
        try (Connection con = open(backup); Statement stmt = con.createStatement()) {
            ResultSet check = stmt.executeQuery("PRAGMA quick_check");
            if (!check.next() || !"ok".equals(check.getString(1))) {
                throw new SQLException("Damaged database");
            }
            ResultSet versions = stmt.executeQuery("SELECT version FROM flyway_schema_history WHERE version IS NOT NULL");
            while (versions.next()) {
                if (MigrationVersion.fromVersion(versions.getString(1)).isNewerThan(currentVersion)) {
                    throw new IllegalArgumentException("This backup is from a newer CocktailPi version. Please update CocktailPi first.");
                }
            }
            Map<String, Long> counts = new LinkedHashMap<>();
            for (String table : List.of("recipes", "ingredients", "pumps", "users")) {
                ResultSet count = stmt.executeQuery("SELECT count(*) FROM " + table);
                count.next();
                counts.put(table, count.getLong(1));
            }
            return counts;
        } catch (SQLException e) {
            throw new IllegalArgumentException("This file isn't a CocktailPi backup.", e);
        }
    }

    /** Stages the uploaded backup and exits, so that it's swapped in when systemd started CocktailPi again. */
    public synchronized void confirmRestore() throws IOException {
        failIfDemoMode();
        // A cocktail or a pump must not be running when CocktailPi exits
        if (!pumpLockService.testAndAcquireGlobal(this)) {
            throw new IllegalStateException("Pumps are in use. Please wait until they're done.");
        }
        try {
            Files.move(sibling(database, UPLOAD), sibling(database, STAGED), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            pumpLockService.releaseGlobal(this);
            throw e;
        }
        logger.info("Restore staged. CocktailPi exits with code {} to be started again with the backup.", RESTART_EXIT_CODE);
        Thread exit = new Thread(() -> {
            try {
                // Lets the response be sent first
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
            System.exit(SpringApplication.exit(context, () -> RESTART_EXIT_CODE));
        });
        // Would inherit the daemon flag of the request thread: the JVM would end with 0 when Tomcat stopped
        exit.setDaemon(false);
        exit.start();
    }

    /** When the last restore failed (milliseconds) or null. */
    public Long getRestoreFailedAt() throws IOException {
        Path failed = sibling(database, RESTORE_FAILED);
        return Files.exists(failed) ? Files.getLastModifiedTime(failed).toMillis() : null;
    }

    private void failIfDemoMode() {
        if (isDemoMode) {
            throw new IllegalStateException("Backup and restore aren't available in demo mode!");
        }
    }

    private static Path databaseFile(String datasourceUrl) {
        return Path.of(datasourceUrl.replaceFirst("^jdbc:sqlite:", "").replaceFirst("\\?.*", ""));
    }

    private static Path sibling(Path database, String suffix) {
        return database.resolveSibling(database.getFileName() + suffix);
    }

    private static Connection open(Path database) throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + database);
    }

    /** Swaps a staged backup in before the database is opened. Returns false if none was staged. */
    static boolean applyStagedRestore(Path database) throws IOException {
        if (!Files.exists(sibling(database, STAGED))) {
            return false;
        }
        Files.deleteIfExists(sibling(database, RESTORE_FAILED));
        // Missing if an earlier start was interrupted after this move
        if (Files.exists(database)) {
            moveDatabase(database, sibling(database, BEFORE_RESTORE));
        }
        moveDatabase(sibling(database, STAGED), database);
        logger.info("Backup restored. The previous database is kept as {}", sibling(database, BEFORE_RESTORE));
        return true;
    }

    /** Puts the database from before the restore back and keeps the restored one for the failure report. */
    static void rollbackRestore(Path database) throws IOException {
        Path failed = sibling(database, RESTORE_FAILED);
        moveDatabase(database, failed);
        Files.setLastModifiedTime(failed, FileTime.fromMillis(System.currentTimeMillis()));
        moveDatabase(sibling(database, BEFORE_RESTORE), database);
        logger.error("CocktailPi couldn't start with the restored backup. The previous database was put back.");
    }

    /** Moves a database together with its write-ahead log, which may still contain committed changes. */
    private static void moveDatabase(Path from, Path to) throws IOException {
        for (String suffix : List.of("", "-wal", "-shm")) {
            Path source = Path.of(from + suffix);
            Path target = Path.of(to + suffix);
            if (Files.exists(source)) {
                Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.deleteIfExists(target);
            }
        }
    }

    /** Registered in main(): has to run before the database is opened, and when the start failed. */
    public static class RestoreOnStartup implements ApplicationListener<SpringApplicationEvent> {
        private Path restored;

        @Override
        public void onApplicationEvent(SpringApplicationEvent event) {
            try {
                if (event instanceof ApplicationEnvironmentPreparedEvent prepared) {
                    Path database = databaseFile(prepared.getEnvironment().getProperty("spring.datasource.url"));
                    if (applyStagedRestore(database)) {
                        restored = database;
                    }
                } else if (event instanceof ApplicationFailedEvent failed && restored != null) {
                    // Closes the connections to the restored database before it's moved
                    if (failed.getApplicationContext() != null) {
                        failed.getApplicationContext().close();
                    }
                    rollbackRestore(restored);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}

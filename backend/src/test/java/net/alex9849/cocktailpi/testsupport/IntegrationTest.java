package net.alex9849.cocktailpi.testsupport;

import org.springframework.boot.test.context.SpringBootTest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Starts the full application against a fresh SQLite database in target/ (migrated and seeded on startup).
 * All integration tests share one application context and therefore one database: use unique names.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:sqlite:target/integration-test-${random.uuid}.db?foreign_keys=on&busy_timeout=10000&journal_mode=wal",
        "alex9849.app.isRaspberryPi=false",
        "alex9849.app.demoMode=false",
        "alex9849.app.disableUpdater=true",
        "spring.jpa.show-sql=false"
})
public @interface IntegrationTest {
}

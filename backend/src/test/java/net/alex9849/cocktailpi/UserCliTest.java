package net.alex9849.cocktailpi;

import com.zaxxer.hikari.HikariDataSource;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.repository.UserRepository;
import net.alex9849.cocktailpi.service.UserService;
import net.alex9849.cocktailpi.testsupport.ApiClient;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import javax.sql.DataSource;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** The command line tool runs against the database of the running server (like on the Pi). */
@IntegrationTest
class UserCliTest {
    @LocalServerPort
    private int port;

    @Autowired
    private DataSource dataSource;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    @Test
    void resetPasswordLetsTheUserLogInWithTheNewPassword() {
        User user = createUser(true);

        assertThat(runCli("user", "reset-password", user.getUsername(), "--password", "newSecret1")).isZero();

        ApiClient.login(port, user.getUsername(), "newSecret1");
    }

    @Test
    void unlockUnlocksALockedUser() {
        User user = createUser(false);

        assertThat(runCli("user", "unlock", user.getUsername())).isZero();

        assertThat(userRepository.findById(user.getId()).orElseThrow().isAccountNonLocked()).isTrue();
    }

    @Test
    void unknownUserFails() {
        assertThat(runCli("user", "unlock", "unknown-" + UUID.randomUUID())).isNotZero();
    }

    private User createUser(boolean accountNonLocked) {
        User user = new User();
        user.setUsername("cli" + UUID.randomUUID().toString().substring(0, 8));
        user.setPassword("oldSecret1");
        user.setAccountNonLocked(accountNonLocked);
        user.setAuthority(ERole.ROLE_USER);
        return userService.createUser(user);
    }

    private int runCli(String... args) {
        System.setProperty("spring.datasource.url", ((HikariDataSource) dataSource).getJdbcUrl());
        try {
            return UserCli.run(args);
        } finally {
            System.clearProperty("spring.datasource.url");
        }
    }
}

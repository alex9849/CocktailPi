package net.alex9849.cocktailpi;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import net.alex9849.cocktailpi.config.security.WebSecurityConfig;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.user.UserDto;
import net.alex9849.cocktailpi.repository.GpioRepository;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.repository.UserRepository;
import net.alex9849.cocktailpi.service.DefaultUserService;
import net.alex9849.cocktailpi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.Console;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * User administration on the command line, e.g. for a forgotten password.
 * <p>
 * Commands:
 * <ul>
 *     <li>{@code java -jar cocktailpi.jar user list} - lists all users with role, locked and autologin (local, remote)</li>
 *     <li>{@code java -jar cocktailpi.jar user reset-password <username>} - asks twice (hidden) for the new password</li>
 *     <li>{@code java -jar cocktailpi.jar user reset-password <username> --password <password>} - sets the new
 *     password directly, for scripts or when there is no console</li>
 *     <li>{@code java -jar cocktailpi.jar user unlock <username>} - unlocks a locked user</li>
 * </ul>
 * Exit code 0 on success, 1 on an unknown user or invalid arguments. Works while the server is running.
 * <p>
 * Only the database (incl. Flyway) and the user service are started: no web server, no hardware. Deliberately no
 * {@code @Configuration}, so the component scan of the server doesn't pick it up.
 */
@EnableAutoConfiguration
@Import({UserService.class, DefaultUserService.class, UserRepository.class, OptionsRepository.class,
        GpioRepository.class})
public class UserCli {
    private static final String USAGE = """
            Usage: java -jar cocktailpi.jar user list
                   java -jar cocktailpi.jar user reset-password <username> [--password <password>]
                   java -jar cocktailpi.jar user unlock <username>""";

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private Validator validator;

    @Bean
    PasswordEncoder passwordEncoder() {
        return WebSecurityConfig.passwordEncoder();
    }

    /** @return the exit code */
    public static int run(String[] args) {
        SpringApplication app = new SpringApplication(UserCli.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.setBannerMode(Banner.Mode.OFF);
        app.setLogStartupInfo(false);
        app.setDefaultProperties(Map.of("logging.level.root", "WARN"));
        // The args aren't passed to Spring: they aren't Spring properties
        try (ConfigurableApplicationContext context = app.run()) {
            return context.getBean(UserCli.class).execute(args);
        }
    }

    private int execute(String[] args) {
        switch (args.length > 1 ? args[1] : "") {
            case "list" -> {
                if (args.length == 2) {
                    return list();
                }
            }
            case "reset-password" -> {
                if (args.length == 3) {
                    return resetPassword(args[2], null);
                }
                if (args.length == 5 && args[3].equals("--password")) {
                    return resetPassword(args[2], args[4]);
                }
            }
            case "unlock" -> {
                if (args.length == 3) {
                    return unlock(args[2]);
                }
            }
            default -> {
            }
        }
        return usage("Invalid arguments.");
    }

    private int list() {
        String format = "%-20s  %-22s  %-6s  %-15s  %s%n";
        System.out.printf(format, "USERNAME", "ROLE", "LOCKED", "AUTOLOGIN LOCAL", "AUTOLOGIN REMOTE");
        for (User user : userService.getUsers()) {
            System.out.printf(format, user.getUsername(), user.getAuthority().getAuthority(),
                    yesNo(!user.isAccountNonLocked()), yesNo(userService.isDefaultUser(user, DefaultUserService.Origin.LOCAL)),
                    yesNo(userService.isDefaultUser(user, DefaultUserService.Origin.REMOTE)));
        }
        return 0;
    }

    private int resetPassword(String username, String password) {
        Optional<User> user = userRepository.findByUsernameIgnoringCase(username);
        if (user.isEmpty()) {
            return usage("User '" + username + "' doesn't exist.");
        }
        if (password == null) {
            Console console = System.console();
            if (console == null) {
                return error("No console available, pass the new password with --password.");
            }
            password = readPassword(console, "New password: ");
            if (!password.equals(readPassword(console, "Repeat the new password: "))) {
                return error("The passwords don't match.");
            }
        }
        Set<ConstraintViolation<UserDto.Request.Create>> violations =
                validator.validateValue(UserDto.Request.Create.class, "password", password);
        if (!violations.isEmpty()) {
            return error("Invalid password: " + violations.iterator().next().getMessage());
        }
        user.get().setPassword(password);
        return update(user.get(), true, "Password of " + user.get().getUsername() + " changed.");
    }

    private int unlock(String username) {
        Optional<User> user = userRepository.findByUsernameIgnoringCase(username);
        if (user.isEmpty()) {
            return usage("User '" + username + "' doesn't exist.");
        }
        if (user.get().isAccountNonLocked()) {
            System.out.println(user.get().getUsername() + " isn't locked, nothing to do.");
            return 0;
        }
        user.get().setAccountNonLocked(true);
        return update(user.get(), false, user.get().getUsername() + " unlocked.");
    }

    private int update(User user, boolean encodePassword, String successMessage) {
        try {
            userService.updateUser(user, encodePassword);
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        }
        System.out.println(successMessage);
        return 0;
    }

    private static String readPassword(Console console, String prompt) {
        return new String(Objects.requireNonNullElse(console.readPassword(prompt), new char[0]));
    }

    private static String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    private static int error(String message) {
        System.err.println(message);
        return 1;
    }

    private static int usage(String message) {
        System.err.println(message);
        System.err.println(USAGE);
        return 1;
    }
}

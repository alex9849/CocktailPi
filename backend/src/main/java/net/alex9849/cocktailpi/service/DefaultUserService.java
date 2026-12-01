package net.alex9849.cocktailpi.service;

import jakarta.servlet.http.HttpServletRequest;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.system.settings.DefaultUserSettingsDto;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;


@Service
@Transactional
public class DefaultUserService {
    public static final String REPO_KEY_IDLE_TIMEOUT = "DEFAULT_USER_IDLE_TIMEOUT_SECONDS";
    public static final String REPO_KEY_BEHIND_REVERSE_PROXY = "BEHIND_REVERSE_PROXY";
    public static final int DEFAULT_IDLE_TIMEOUT_SECONDS = 5 * 60;
    public static final int MIN_IDLE_TIMEOUT_SECONDS = 10;
    public static final int MAX_IDLE_TIMEOUT_SECONDS = 24 * 60 * 60;

    /** Where a request comes from. Each origin has its own default user. */
    public enum Origin {
        LOCAL("DEFAULT_USER_ID"), REMOTE("DEFAULT_USER_ID_REMOTE");

        public final String repoKey;

        Origin(String repoKey) {
            this.repoKey = repoKey;
        }
    }

    @Value("${alex9849.app.demoMode}")
    private boolean isDemoMode;

    @Autowired
    private OptionsRepository optionsRepository;

    @Autowired
    private UserRepository userRepository;


    /**
     * The client address is the address of the connection. Behind a reverse proxy that is the proxy, so the last
     * X-Forwarded-For entry is used instead: the one the proxy appended. The entries before it come from the client
     * and could be anything. Without the setting the header is ignored: anyone could send it.
     */
    public Origin originOf(HttpServletRequest request) {
        String address = request.getRemoteAddr();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor) && isBehindReverseProxy()) {
            String[] addresses = forwardedFor.split(",");
            address = addresses[addresses.length - 1].trim();
        }
        boolean loopback = address.startsWith("127.") || address.startsWith("::ffff:127.")
                || address.equals("::1") || address.equals("0:0:0:0:0:0:0:1");
        return loopback ? Origin.LOCAL : Origin.REMOTE;
    }

    public boolean isBehindReverseProxy() {
        return Boolean.parseBoolean(optionsRepository.getOption(REPO_KEY_BEHIND_REVERSE_PROXY).orElse("false"));
    }

    public void setBehindReverseProxy(boolean behindReverseProxy) {
        if (isDemoMode) {
            throw new IllegalArgumentException("Not allowed in demo-mode!");
        }
        optionsRepository.setOption(REPO_KEY_BEHIND_REVERSE_PROXY, String.valueOf(behindReverseProxy));
    }

    /**
     * @return the id of the configured default user (the user doesn't need to exist anymore)
     */
    public Optional<Long> getDefaultUserId(Origin origin) {
        return optionsRepository.getOption(origin.repoKey).flatMap(value -> {
            try {
                return Optional.of(Long.parseLong(value));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        });
    }

    /**
     * @return the default user, if one is configured and the user can currently be logged in (exists, not locked)
     */
    public Optional<User> getActiveDefaultUser(Origin origin) {
        return getDefaultUserId(origin).flatMap(userRepository::findById).filter(User::isAccountNonLocked);
    }

    /**
     * @param userId the id of the new default user or null to disable the automatic login
     * @return the new default user or null
     */
    public User setDefaultUser(Origin origin, Long userId) {
        if (isDemoMode) {
            throw new IllegalArgumentException("Not allowed in demo-mode!");
        }
        if (userId == null) {
            optionsRepository.delOption(origin.repoKey, false);
            return null;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User doesn't exist!"));
        optionsRepository.setOption(origin.repoKey, String.valueOf(user.getId()));
        return user;
    }

    /**
     * Password sessions on a device with auto-login (e.g. switch user on the touchscreen) return to the default user
     * after this idle time. The timer runs in the clients.
     * @return the idle time in seconds, 0 if they never return automatically
     */
    public int getIdleTimeoutSeconds() {
        return optionsRepository.getOption(REPO_KEY_IDLE_TIMEOUT).map(value -> {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return DEFAULT_IDLE_TIMEOUT_SECONDS;
            }
        }).orElse(DEFAULT_IDLE_TIMEOUT_SECONDS);
    }

    public void setIdleTimeoutSeconds(int seconds) {
        if (isDemoMode) {
            throw new IllegalArgumentException("Not allowed in demo-mode!");
        }
        if (seconds != 0 && (seconds < MIN_IDLE_TIMEOUT_SECONDS || seconds > MAX_IDLE_TIMEOUT_SECONDS)) {
            throw new IllegalArgumentException("The idle timeout must be 0 (off) or between " + MIN_IDLE_TIMEOUT_SECONDS
                    + " and " + MAX_IDLE_TIMEOUT_SECONDS + " seconds!");
        }
        optionsRepository.setOption(REPO_KEY_IDLE_TIMEOUT, String.valueOf(seconds));
    }

    /**
     * Applies the default user values of a user save request (in the transaction of the save: nothing is changed if
     * one of them is invalid). Like the default glass: marking a user replaces the previous default user of that
     * origin, unmarking the default user turns the automatic login of that origin off.
     * @param defaultUserLocal null: unchanged
     * @param defaultUserRemote null: unchanged
     * @param idleTimeoutSeconds null: unchanged
     */
    public void applyUserSettings(long userId, Boolean defaultUserLocal, Boolean defaultUserRemote,
                                  Integer idleTimeoutSeconds) {
        if (idleTimeoutSeconds != null && idleTimeoutSeconds != getIdleTimeoutSeconds()) {
            setIdleTimeoutSeconds(idleTimeoutSeconds);
        }
        applyDefaultUser(Origin.LOCAL, userId, defaultUserLocal);
        applyDefaultUser(Origin.REMOTE, userId, defaultUserRemote);
    }

    private void applyDefaultUser(Origin origin, long userId, Boolean defaultUser) {
        if (defaultUser != null && defaultUser != isConfiguredDefaultUser(origin, userId)) {
            setDefaultUser(origin, defaultUser ? userId : null);
        }
    }

    /** What every client may know about the default user of its origin (no login required). */
    public DefaultUserSettingsDto.Response.Public getPublicStatus(Origin origin) {
        return new DefaultUserSettingsDto.Response.Public(getActiveDefaultUser(origin).orElse(null),
                getIdleTimeoutSeconds());
    }

    /**
     * Has to be called when a user gets deleted. User ids can be reused by SQLite, so the setting must not survive
     * the deletion of the user, otherwise the next created user could silently become the default user.
     */
    public void onUserDeleted(long userId) {
        for (Origin origin : Origin.values()) {
            if (isConfiguredDefaultUser(origin, userId)) {
                optionsRepository.delOption(origin.repoKey, false);
            }
        }
    }


    /** @return true if the user is the configured default user of the origin (also if it is locked) */
    public boolean isConfiguredDefaultUser(Origin origin, long userId) {
        return getDefaultUserId(origin).map(id -> id == userId).orElse(false);
    }
}

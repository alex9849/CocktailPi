package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.system.settings.DefaultUserSettingsDto;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * The optional "default user": requests without a token are authenticated as this user (password-less session,
 * see AuthTokenFilter). The setting is stored as user id in the options table. It is only <i>active</i> if the user
 * still exists and isn't locked.
 */
@Service
@Transactional
public class DefaultUserService {
    public static final String REPO_KEY_DEFAULT_USER_ID = "DEFAULT_USER_ID";
    public static final String REPO_KEY_IDLE_TIMEOUT = "DEFAULT_USER_IDLE_TIMEOUT_SECONDS";
    public static final int DEFAULT_IDLE_TIMEOUT_SECONDS = 5 * 60;
    public static final int MIN_IDLE_TIMEOUT_SECONDS = 10;
    public static final int MAX_IDLE_TIMEOUT_SECONDS = 24 * 60 * 60;

    @Value("${alex9849.app.demoMode}")
    private boolean isDemoMode;

    @Autowired
    private OptionsRepository optionsRepository;

    @Autowired
    private UserRepository userRepository;


    /**
     * @return the id of the configured default user (the user doesn't need to exist anymore)
     */
    public Optional<Long> getDefaultUserId() {
        return optionsRepository.getOption(REPO_KEY_DEFAULT_USER_ID).flatMap(value -> {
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
    public Optional<User> getActiveDefaultUser() {
        return getDefaultUserId().flatMap(userRepository::findById).filter(User::isAccountNonLocked);
    }

    /**
     * @param userId the id of the new default user or null to disable the automatic login
     * @return the new default user or null
     */
    public User setDefaultUser(Long userId) {
        if (isDemoMode) {
            throw new IllegalArgumentException("Not allowed in demo-mode!");
        }
        if (userId == null) {
            optionsRepository.delOption(REPO_KEY_DEFAULT_USER_ID, false);
            return null;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User doesn't exist!"));
        optionsRepository.setOption(REPO_KEY_DEFAULT_USER_ID, String.valueOf(user.getId()));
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
     * one of them is invalid). Like the default glass: marking a user replaces the previous default user, unmarking
     * the default user turns the automatic login off.
     * @param defaultUser null: unchanged
     * @param idleTimeoutSeconds null: unchanged
     */
    public void applyUserSettings(long userId, Boolean defaultUser, Integer idleTimeoutSeconds) {
        if (idleTimeoutSeconds != null && idleTimeoutSeconds != getIdleTimeoutSeconds()) {
            setIdleTimeoutSeconds(idleTimeoutSeconds);
        }
        if (defaultUser == null || defaultUser == isConfiguredDefaultUser(userId)) {
            return;
        }
        setDefaultUser(defaultUser ? userId : null);
    }

    /** What every client may know (no login required), also pushed over the websocket. */
    public DefaultUserSettingsDto.Response.Public getPublicStatus() {
        return new DefaultUserSettingsDto.Response.Public(getActiveDefaultUser().orElse(null), getIdleTimeoutSeconds());
    }

    /**
     * Has to be called when a user gets deleted. User ids can be reused by SQLite, so the setting must not survive
     * the deletion of the user, otherwise the next created user could silently become the default user.
     */
    public void onUserDeleted(long userId) {
        if (isConfiguredDefaultUser(userId)) {
            optionsRepository.delOption(REPO_KEY_DEFAULT_USER_ID, false);
        }
    }


    /** @return true if the user is the configured default user (also if it is locked) */
    public boolean isConfiguredDefaultUser(long userId) {
        return getDefaultUserId().map(id -> id == userId).orElse(false);
    }
}

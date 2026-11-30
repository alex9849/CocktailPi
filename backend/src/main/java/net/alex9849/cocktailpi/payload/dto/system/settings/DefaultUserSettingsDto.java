package net.alex9849.cocktailpi.payload.dto.system.settings;

import lombok.*;
import net.alex9849.cocktailpi.model.user.User;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DefaultUserSettingsDto {

    /** Elevated (password) sessions return to the default user after this idle time. 0: never. */
    private interface IIdleTimeout { Integer getIdleTimeoutSeconds(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Response {
        /** Public view (no login required): only whether the automatic login is available and for whom. */
        @Getter @Setter @EqualsAndHashCode
        public static class Public implements IIdleTimeout {
            boolean active;
            String username;
            Integer idleTimeoutSeconds;

            public Public(User activeDefaultUser, int idleTimeoutSeconds) {
                this.idleTimeoutSeconds = idleTimeoutSeconds;
                this.active = activeDefaultUser != null;
                if (activeDefaultUser != null) {
                    this.username = activeDefaultUser.getUsername();
                }
            }
        }
    }
}

package net.alex9849.cocktailpi.payload.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.util.List;
import net.alex9849.cocktailpi.model.user.ConsumptionLimit;
import net.alex9849.cocktailpi.model.user.User;
import org.springframework.beans.BeanUtils;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserDto {
    public interface Id { long getId(); }
    public interface Username { @NotNull @Size(min = 3, max = 20) String getUsername(); }
    public interface IsAccountNonLocked { @NotNull boolean isAccountNonLocked(); }
    public interface Password { @NotBlank @Size(min = 6, max = 40) String getPassword(); }
    public interface AdminLevel { int getAdminLevel(); }
    public interface DefaultUser { Boolean getDefaultUserLocal(); Boolean getDefaultUserRemote(); }
    public interface DefaultUserIdleTimeout { Integer getDefaultUserIdleTimeoutSeconds(); }
    public interface RestrictionLevelId { Long getRestrictionLevelId(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Request {
        @Getter @Setter @EqualsAndHashCode
        public static class Create implements Username, IsAccountNonLocked, Password, AdminLevel, DefaultUser,
                DefaultUserIdleTimeout, RestrictionLevelId {
            String username;
            boolean isAccountNonLocked;
            String password;
            int adminLevel;
            Boolean defaultUserLocal;
            Boolean defaultUserRemote;
            Integer defaultUserIdleTimeoutSeconds;
            Long restrictionLevelId;
            List<ConsumptionLimit> consumptionLimits;
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Response {
        @Getter @Setter @EqualsAndHashCode
        public static class Detailed implements Id, Username, IsAccountNonLocked, AdminLevel, DefaultUser, RestrictionLevelId {
            long id;
            String username;
            boolean isAccountNonLocked;
            int adminLevel;
            Long restrictionLevelId;
            List<ConsumptionLimit> consumptionLimits;
            /** Only reported by the user endpoint (null: not included). Also true if the user is locked. */
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Boolean defaultUserLocal;
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Boolean defaultUserRemote;

            public Detailed(User user) {
                BeanUtils.copyProperties(user, this);
                if(user.getAuthority() != null) {
                    this.adminLevel = user.getAuthority().getLevel();
                }
            }

            public Detailed(User user, boolean defaultUserLocal, boolean defaultUserRemote) {
                this(user);
                this.defaultUserLocal = defaultUserLocal;
                this.defaultUserRemote = defaultUserRemote;
            }
        }
    }
}

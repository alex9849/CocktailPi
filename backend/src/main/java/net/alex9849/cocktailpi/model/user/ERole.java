package net.alex9849.cocktailpi.model.user;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;

public enum ERole implements GrantedAuthority {
    // Users store the role name, so the levels can be changed without a migration.
    ROLE_CATALOG("CATALOG", 0), // read-only: browse recipes and collections, no ordering
    ROLE_USER("USER", 1),
    ROLE_RECIPE_CREATOR("RECIPE_CREATOR", 2),
    ROLE_PUMP_INGREDIENT_EDITOR("PUMP_INGREDIENT_EDITOR", 3),
    ROLE_ADMIN("ADMIN", 4),
    ROLE_SUPER_ADMIN("SUPER_ADMIN", 5);

    private final String roleName;

    @Getter
    private final int level;

    ERole(String roleName, int level) {
        this.roleName = roleName;
        this.level = level;
    }

    @Override
    public String getAuthority() {
        return roleName;
    }

}

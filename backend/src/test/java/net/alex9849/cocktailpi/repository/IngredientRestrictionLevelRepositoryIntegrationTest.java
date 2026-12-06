package net.alex9849.cocktailpi.repository;

import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import net.alex9849.cocktailpi.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full access is protected by the repository itself, not only by the service.
 */
@IntegrationTest
class IngredientRestrictionLevelRepositoryIntegrationTest {
    @Autowired
    private IngredientRestrictionLevelRepository restrictionLevelRepository;

    @Test
    void fullAccessCannotBeDeletedOrChanged() {
        IngredientRestrictionLevel fullAccess = fullAccess();
        assertThat(restrictionLevelRepository.delete(fullAccess.getId())).isFalse();

        IngredientRestrictionLevel changed = new IngredientRestrictionLevel();
        changed.setId(fullAccess.getId());
        changed.setName("Renamed");
        changed.setPosition(1);
        assertThat(restrictionLevelRepository.update(changed)).isFalse();

        IngredientRestrictionLevel afterwards = fullAccess();
        assertThat(afterwards.getId()).isEqualTo(fullAccess.getId());
        assertThat(afterwards.getName()).isEqualTo(fullAccess.getName());
    }

    private IngredientRestrictionLevel fullAccess() {
        List<IngredientRestrictionLevel> levels = restrictionLevelRepository.findAll();
        IngredientRestrictionLevel fullAccess = levels.get(levels.size() - 1);
        assertThat(fullAccess.getPosition()).isEqualTo(IngredientRestrictionLevel.FULL_ACCESS_POSITION);
        return fullAccess;
    }
}

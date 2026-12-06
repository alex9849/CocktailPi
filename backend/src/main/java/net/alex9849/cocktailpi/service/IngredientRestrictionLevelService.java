package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.ingredientrestrictionlevel.IngredientRestrictionLevelDto;
import net.alex9849.cocktailpi.repository.IngredientRepository;
import net.alex9849.cocktailpi.repository.IngredientRestrictionLevelRepository;
import net.alex9849.cocktailpi.repository.RecipeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class IngredientRestrictionLevelService {

    @Autowired
    private IngredientRestrictionLevelRepository restrictionLevelRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    /** Starts with Public (no level: id null, position 0) and ends with Full access. */
    public List<IngredientRestrictionLevel> getAll() {
        return restrictionLevelRepository.findAll();
    }

    public IngredientRestrictionLevel getById(long id) {
        return restrictionLevelRepository.findById(id).orElse(null);
    }

    /** New levels are the most restricted ones below Full access. */
    public IngredientRestrictionLevel create(IngredientRestrictionLevel level) {
        if(restrictionLevelRepository.findByNameIgnoringCase(level.getName()).isPresent()) {
            throw new IllegalArgumentException("Restriction level already exists!");
        }
        level.setPosition(getManagedLevels().size() + 1);
        return restrictionLevelRepository.create(level);
    }

    /** Renames the level and moves it to its position. The other levels move up or down. */
    public IngredientRestrictionLevel update(IngredientRestrictionLevel level) {
        Optional<IngredientRestrictionLevel> levelWithName = restrictionLevelRepository.findByNameIgnoringCase(level.getName());
        if(levelWithName.isPresent() && !Objects.equals(levelWithName.get().getId(), level.getId())) {
            throw new IllegalArgumentException("Restriction level with this name already exists!");
        }
        List<IngredientRestrictionLevel> levels = getManagedLevels();
        if(!levels.removeIf(existing -> Objects.equals(existing.getId(), level.getId()))) {
            throw new IllegalArgumentException("This restriction level can't be changed!");
        }
        levels.add(Math.max(0, Math.min(levels.size(), level.getPosition() - 1)), level);
        savePositions(levels);
        return level;
    }

    /** The users and ingredients of the level get no level (database: ON DELETE SET NULL). */
    public void delete(long id) {
        IngredientRestrictionLevel level = getById(id);
        if(level != null && level.isFixed()) {
            throw new IllegalArgumentException("This restriction level can't be deleted!");
        }
        restrictionLevelRepository.delete(id);
        savePositions(getManagedLevels());
    }

    /** @return the levels between Public and Full access, ordered by position */
    private List<IngredientRestrictionLevel> getManagedLevels() {
        return restrictionLevelRepository.findAll().stream()
                .filter(level -> !level.isFixed())
                .collect(Collectors.toList());
    }

    /** Numbers the managed levels in the order of the list, starting with 1. */
    private void savePositions(List<IngredientRestrictionLevel> levels) {
        for (int i = 0; i < levels.size(); i++) {
            levels.get(i).setPosition(i + 1);
            restrictionLevelRepository.update(levels.get(i));
        }
    }

    /**
     * A level works like a clearance: its users may use the ingredients of their level and of the levels below.
     * Users without a level may only use the ingredients without a level.
     * @return the position of the current request's user's level, 0 for no level, null if it isn't restricted
     */
    private Integer getCurrentClearance() {
        // no user (e.g. startup or background tasks): the system itself, not restricted
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth == null || !(auth.getPrincipal() instanceof User user) || user.getAuthorities().contains(ERole.ROLE_ADMIN)) {
            return null;
        }
        if(user.getRestrictionLevelId() == null) {
            return 0;
        }
        return restrictionLevelRepository.findById(user.getRestrictionLevelId())
                .map(IngredientRestrictionLevel::getPosition).orElse(0);
    }

    /** @return the ids of the recipes the current request may see, null if it isn't restricted */
    public Set<Long> getAvailableRecipeIds() {
        Integer clearance = getCurrentClearance();
        if(clearance == null) {
            return null;
        }
        return recipeRepository.getIdsAvailableForClearance(clearance);
    }

    /** @return the ids of the ingredients the current request may use, null if it isn't restricted */
    public Set<Long> getAvailableIngredientIds() {
        Integer clearance = getCurrentClearance();
        if(clearance == null) {
            return null;
        }
        return ingredientRepository.findIdsAvailableForClearance(clearance);
    }

    public boolean isAvailable(Ingredient ingredient) {
        Set<Long> availableIngredientIds = getAvailableIngredientIds();
        return availableIngredientIds == null || availableIngredientIds.contains(ingredient.getId());
    }

    public IngredientRestrictionLevel fromDto(IngredientRestrictionLevelDto.Request.Create levelDto) {
        IngredientRestrictionLevel level = new IngredientRestrictionLevel();
        BeanUtils.copyProperties(levelDto, level);
        return level;
    }
}

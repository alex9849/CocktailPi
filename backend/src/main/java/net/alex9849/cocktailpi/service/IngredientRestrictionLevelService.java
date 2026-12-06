package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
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

@Service
@Transactional
public class IngredientRestrictionLevelService {

    @Autowired
    private IngredientRestrictionLevelRepository restrictionLevelRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    /** Starts with the users and ingredients without a level (id null, position 0). */
    public List<IngredientRestrictionLevel> getAll() {
        return restrictionLevelRepository.findAll();
    }

    public IngredientRestrictionLevel getById(long id) {
        return restrictionLevelRepository.findById(id).orElse(null);
    }

    /** New levels are the most restricted ones. */
    public IngredientRestrictionLevel create(IngredientRestrictionLevel level) {
        if(restrictionLevelRepository.findByNameIgnoringCase(level.getName()).isPresent()) {
            throw new IllegalArgumentException("Restriction level already exists!");
        }
        level.setPosition(restrictionLevelRepository.findAll().size());
        return restrictionLevelRepository.create(level);
    }

    /** Renames the level and moves it to its position. The other levels move up or down. */
    public IngredientRestrictionLevel update(IngredientRestrictionLevel level) {
        Optional<IngredientRestrictionLevel> levelWithName = restrictionLevelRepository.findByNameIgnoringCase(level.getName());
        if(levelWithName.isPresent() && !Objects.equals(levelWithName.get().getId(), level.getId())) {
            throw new IllegalArgumentException("Restriction level with this name already exists!");
        }
        List<IngredientRestrictionLevel> levels = restrictionLevelRepository.findAll();
        if(!levels.removeIf(existing -> Objects.equals(existing.getId(), level.getId()))) {
            throw new IllegalArgumentException("Restriction level doesn't exist!");
        }
        levels.add(Math.max(1, Math.min(levels.size(), level.getPosition())), level);
        savePositions(levels);
        return level;
    }

    /** @param moveToLevelId the level that gets the users and ingredients of the deleted level, null: no level */
    public void delete(long id, Long moveToLevelId) {
        if(Objects.equals(id, moveToLevelId)
                || moveToLevelId != null && restrictionLevelRepository.findById(moveToLevelId).isEmpty()) {
            throw new IllegalArgumentException("Users and ingredients need another level to move to!");
        }
        restrictionLevelRepository.moveUsersAndIngredients(id, moveToLevelId);
        restrictionLevelRepository.delete(id);
        savePositions(restrictionLevelRepository.findAll());
    }

    /** Numbers the levels in the order of the list, which starts with the entry without a level at position 0. */
    private void savePositions(List<IngredientRestrictionLevel> levels) {
        for (int i = 1; i < levels.size(); i++) {
            levels.get(i).setPosition(i);
            restrictionLevelRepository.update(levels.get(i));
        }
    }

    /** @return the restriction level of the current request's user, null if it isn't restricted */
    private Long getCurrentRestrictionLevelId() {
        // no user (e.g. startup or background tasks): the system itself, not restricted
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth != null && auth.getPrincipal() instanceof User user) {
            return user.getRestrictionLevelId();
        }
        return null;
    }

    /** @return the ids of the recipes the current request may see, null if it isn't restricted */
    public Set<Long> getAvailableRecipeIds() {
        Long restrictionLevelId = getCurrentRestrictionLevelId();
        if(restrictionLevelId == null) {
            return null;
        }
        return recipeRepository.getIdsAvailableForRestrictionLevel(restrictionLevelId);
    }

    /** @return the ids of the ingredients the current request may use, null if it isn't restricted */
    public Set<Long> getAvailableIngredientIds() {
        Long restrictionLevelId = getCurrentRestrictionLevelId();
        if(restrictionLevelId == null) {
            return null;
        }
        return ingredientRepository.findIdsAvailableForRestrictionLevel(restrictionLevelId);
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

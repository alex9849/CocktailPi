package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.Collection;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.repository.CollectionRepository;
import net.alex9849.cocktailpi.repository.OptionsRepository;
import net.alex9849.cocktailpi.repository.OrderQueueRepository;
import net.alex9849.cocktailpi.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

/**
 * Event mode ("menu for the evening"): while active, one collection is the whole recipe inventory for everyone
 * below admin. Stored as collection id in the options table, no entry: off.
 */
@Service
@Transactional
public class EventModeService {
    public static final String REPO_KEY_COLLECTION_ID = "EVENT_MODE_COLLECTION_ID";

    @Value("${alex9849.app.demoMode}")
    private boolean isDemoMode;

    @Autowired
    private OptionsRepository optionsRepository;

    @Autowired
    private CollectionRepository collectionRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private OrderQueueRepository orderQueueRepository;

    @Autowired
    private WebSocketService webSocketService;

    public Optional<Long> getCollectionId() {
        return optionsRepository.getOption(REPO_KEY_COLLECTION_ID).map(Long::parseLong);
    }

    public Optional<Collection> getCollection() {
        return getCollectionId().flatMap(id -> collectionRepository.findByIds(id).stream().findFirst());
    }

    /** @param collectionId null turns the event mode off */
    public void setCollection(Long collectionId) {
        if (collectionId == null) {
            optionsRepository.delOption(REPO_KEY_COLLECTION_ID, false);
        } else {
            if (isDemoMode) {
                throw new IllegalArgumentException("Event mode isn't available in demo-mode!");
            }
            if (collectionRepository.findByIds(collectionId).isEmpty()) {
                throw new IllegalArgumentException("Collection doesn't exist!");
            }
            optionsRepository.setOption(REPO_KEY_COLLECTION_ID, String.valueOf(collectionId));
        }
        webSocketService.invalidateGlobalSettings();
        webSocketService.broadcastOrderQueue(orderQueueRepository.findAll(collectionId));
    }

    /** @return true if the current request is restricted to the event collection (admins are exempt) */
    public boolean isRestricted() {
        if (getCollectionId().isEmpty()) {
            return false;
        }
        // no user (e.g. startup or background tasks): the system itself, not restricted
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof User user
                && !user.getAuthorities().contains(ERole.ROLE_ADMIN);
    }

    /** @return the ids of the recipes the current request may see, null if it isn't restricted */
    public Set<Long> getVisibleRecipeIds() {
        if (!isRestricted()) {
            return null;
        }
        return recipeRepository.findIdsInCollection(getCollectionId().get());
    }

    public void onRecipeCreated(long recipeId) {
        getCollectionId().ifPresent(id -> collectionRepository.addRecipe(id, recipeId));
    }

    /** Has to be called before a collection gets deleted: collection ids can be reused by SQLite. */
    public void onCollectionDeleted(long collectionId) {
        if (getCollectionId().map(id -> id == collectionId).orElse(false)) {
            setCollection(null);
        }
    }

    /** Has to be called before a user gets deleted: its collections are deleted with it. */
    public void onUserDeleted(long userId) {
        if (getCollection().map(c -> c.getOwnerId() == userId).orElse(false)) {
            setCollection(null);
        }
    }
}

package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.Collection;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.payload.dto.collection.CollectionDto;
import net.alex9849.cocktailpi.repository.CollectionRepository;
import net.alex9849.cocktailpi.repository.RecipeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CollectionService {
    @Autowired
    private CollectionRepository collectionRepository;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private EventModeService eventModeService;

    @Autowired
    private IngredientRestrictionLevelService restrictionLevelService;

    @Autowired
    private RecipeRepository recipeRepository;

    public Collection createCollection(Collection collection) {
        Set<Long> idsWithName = collectionRepository.findIdsByName(collection.getName());
        if(!idsWithName.isEmpty()) {
            throw new IllegalArgumentException("A collection with that name already exists!");
        }
        return collectionRepository.create(collection);
    }

    public Collection updateCollection(Collection collection, byte[] image, boolean removeImage) {
        if(collectionRepository.findByIds(collection.getId()).isEmpty()) {
            throw new IllegalArgumentException("Collection doesn't exist!");
        }
        Set<Long> idsWithName = collectionRepository.findIdsByName(collection.getName());
        if(idsWithName.stream().anyMatch(x -> x != collection.getId())) {
            throw new IllegalArgumentException("A collection with that name already exists!");
        }

        collectionRepository.update(collection);
        if(removeImage) {
            collectionRepository.setImage(collection.getId(), null);
        }
        if(image != null) {
            collectionRepository.setImage(collection.getId(), image);
        }

        return collectionRepository.findByIds(collection.getId()).get(0);
    }

    public boolean deleteCollection(long id) {
        eventModeService.onCollectionDeleted(id);
        return collectionRepository.delete(id);
    }

    public boolean addRecipe(long recipeId, long collectionId) {
        List<Collection> foundCollections = collectionRepository.findByIds(collectionId);
        if(foundCollections.isEmpty()) {
            throw new IllegalArgumentException("Collection not found!");
        }
        Collection collection = foundCollections.get(0);
        Recipe foundRecipe = recipeService.getById(recipeId);
        if(foundRecipe == null) {
            throw new IllegalArgumentException("Recipe not found!");
        }
        collectionRepository.removeRecipe(collectionId, recipeId);
        return collectionRepository.addRecipe(collectionId, recipeId);
    }

    public boolean removeRecipe(long recipeId, long collectionId) {
        return collectionRepository.removeRecipe(collectionId, recipeId);
    }

    public Collection getCollectionById(long id) {
        List<Collection> collections = countAvailableRecipes(collectionRepository.findByIds(id));
        if(collections.isEmpty()) {
            return null;
        }
        return collections.get(0);
    }

    public List<Collection> getCollectionsByOwner(long userId) {
        Set<Long> ids = collectionRepository.findIdsOwnedByUser(userId);
        if(ids.isEmpty()) {
            return new ArrayList<>();
        }
        return countAvailableRecipes(collectionRepository.findByIds(ids.toArray(new Long[1])));
    }

    public List<Collection> getCollectionsContainingRecipe(long recipeId) {
        Set<Long> ids = collectionRepository.findIdsContainingRecipe(recipeId);
        if(ids.isEmpty()) {
            return new ArrayList<>();
        }
        return countAvailableRecipes(collectionRepository.findByIds(ids.toArray(new Long[0])));
    }

    public Collection fromDto(CollectionDto.Request.Create collectionDto, long ownerId) {
        if(collectionDto == null) {
            return null;
        }
        Collection collection = new Collection();
        BeanUtils.copyProperties(collectionDto, collection);
        collection.setOwnerId(ownerId);
        return collection;
    }

    public byte[] getImage(long collectionId) {
        return collectionRepository.getImage(collectionId).orElse(null);
    }

    public List<Collection> getAll() {
        Set<Long> ids = collectionRepository.findAllIds();
        if(ids.isEmpty()) {
            return new ArrayList<>();
        }
        return countAvailableRecipes(collectionRepository.findByIds(ids.toArray(new Long[1])));
    }

    /** The size of a collection only counts the recipes the user of the current request may see. */
    private List<Collection> countAvailableRecipes(List<Collection> collections) {
        Set<Long> availableIds = restrictionLevelService.getAvailableRecipeIds();
        if(availableIds != null) {
            for(Collection collection : collections) {
                Set<Long> recipeIds = recipeRepository.findIdsInCollection(collection.getId());
                recipeIds.retainAll(availableIds);
                collection.setSize(recipeIds.size());
            }
        }
        return collections;
    }

    public List<Collection> getCollectionsByName(String name) {
        Set<Long> collectionsWithName = collectionRepository.findIdsByName(name);
        if (collectionsWithName.isEmpty()) {
            return new ArrayList<>();
        }
        return collectionRepository.findByIds(collectionsWithName.toArray(new Long[1]));
    }
}

package net.alex9849.cocktailpi.payload.dto.cocktail;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import net.alex9849.cocktailpi.model.cocktail.OrderHistoryEntry;
import net.alex9849.cocktailpi.model.cocktail.OrderQueueEntry;
import org.springframework.beans.BeanUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderQueueEntryDto {
    private interface Id { long getId(); }
    private interface UserId { long getUserId(); }
    private interface Name { @NotBlank @Size(max = 30) String getName(); }
    private interface OrderConfiguration { @Valid @NotNull CocktailOrderConfigurationDto.Request.Create getOrderConfiguration(); }
    private interface RecipeId { Long getRecipeId(); }
    private interface IngredientId { Long getIngredientId(); }
    private interface RecipeName { String getRecipeName(); }
    private interface GlassId { Long getGlassId(); }
    private interface QueuedOrderConfiguration { OrderHistoryEntry.OrderConfiguration getOrderConfiguration(); }
    private interface QueuedAt { long getQueuedAt(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Request {
        @Getter @Setter @EqualsAndHashCode
        public static class Create implements Name, OrderConfiguration {
            String name;
            CocktailOrderConfigurationDto.Request.Create orderConfiguration;
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Response {
        @Getter @Setter @EqualsAndHashCode
        public static class Detailed implements Id, UserId, Name, RecipeId, IngredientId, RecipeName, GlassId,
                QueuedOrderConfiguration, QueuedAt {
            long id;
            long userId;
            String name;
            Long recipeId;
            Long ingredientId;
            String recipeName;
            Long glassId;
            OrderHistoryEntry.OrderConfiguration orderConfiguration;
            long queuedAt;

            public Detailed(OrderQueueEntry entry) {
                BeanUtils.copyProperties(entry, this);
            }
        }
    }
}

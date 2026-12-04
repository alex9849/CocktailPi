package net.alex9849.cocktailpi.payload.dto.cocktail;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderQueueEntryDto {
    private interface Name { @NotBlank @Size(max = 30) String getName(); }
    private interface OrderConfiguration { @Valid @NotNull CocktailOrderConfigurationDto.Request.Create getOrderConfiguration(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Request {
        @Getter @Setter @EqualsAndHashCode
        public static class Create implements Name, OrderConfiguration {
            String name;
            CocktailOrderConfigurationDto.Request.Create orderConfiguration;
        }
    }
}

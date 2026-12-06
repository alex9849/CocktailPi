package net.alex9849.cocktailpi.payload.dto.ingredientrestrictionlevel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import org.springframework.beans.BeanUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class IngredientRestrictionLevelDto {
    private interface Id { long getId(); }
    private interface Name { @NotBlank @Size(max = 40) String getName(); }
    /** 1 = the least restricted level. Ignored on creation: new levels are added as most restricted. */
    private interface Position { int getPosition(); }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Request {
        @Getter @Setter @EqualsAndHashCode
        public static class Create implements Name, Position {
            String name;
            int position;
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Duplex {
        @Getter @Setter @EqualsAndHashCode
        public static class Detailed implements Id, Name, Position {
            long id;
            String name;
            int position;

            public Detailed(IngredientRestrictionLevel level) {
                BeanUtils.copyProperties(level, this);
            }
        }
    }
}

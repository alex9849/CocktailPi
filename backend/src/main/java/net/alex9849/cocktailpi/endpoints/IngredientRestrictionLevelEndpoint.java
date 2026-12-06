package net.alex9849.cocktailpi.endpoints;

import jakarta.validation.Valid;
import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import net.alex9849.cocktailpi.payload.dto.ingredientrestrictionlevel.IngredientRestrictionLevelDto;
import net.alex9849.cocktailpi.service.IngredientRestrictionLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping(value = "/api/ingredientrestrictionlevel/")
public class IngredientRestrictionLevelEndpoint {

    @Autowired
    private IngredientRestrictionLevelService restrictionLevelService;

    @RequestMapping(value = "", method = RequestMethod.GET)
    public ResponseEntity<?> getAllRestrictionLevels() {
        return ResponseEntity.ok(restrictionLevelService.getAll()
                .stream().map(IngredientRestrictionLevelDto.Duplex.Detailed::new).toList());
    }

    @RequestMapping(value = "", method = RequestMethod.POST)
    public ResponseEntity<?> createRestrictionLevel(@Valid @RequestBody IngredientRestrictionLevelDto.Request.Create levelDto,
                                                    UriComponentsBuilder uriBuilder) {
        IngredientRestrictionLevel level = restrictionLevelService.create(restrictionLevelService.fromDto(levelDto));
        UriComponents uriComponents = uriBuilder.path("/api/ingredientrestrictionlevel/{id}").buildAndExpand(level.getId());
        return ResponseEntity.created(uriComponents.toUri()).body(new IngredientRestrictionLevelDto.Duplex.Detailed(level));
    }

    @RequestMapping(value = "{id}", method = RequestMethod.PUT)
    public ResponseEntity<?> updateRestrictionLevel(@PathVariable(value = "id") long id,
                                                    @Valid @RequestBody IngredientRestrictionLevelDto.Request.Create levelDto) {
        if(restrictionLevelService.getById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        IngredientRestrictionLevel level = restrictionLevelService.fromDto(levelDto);
        level.setId(id);
        restrictionLevelService.update(level);
        return ResponseEntity.ok().build();
    }

    /** @param moveTo the level that gets the users and ingredients of the deleted one, none: no level */
    @RequestMapping(value = "{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> deleteRestrictionLevel(@PathVariable(value = "id") long id,
                                                    @RequestParam(value = "moveTo", required = false) Long moveTo) {
        restrictionLevelService.delete(id, moveTo);
        return ResponseEntity.ok().build();
    }
}

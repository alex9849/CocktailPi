package net.alex9849.cocktailpi.config.seed;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.CollectionType;
import net.alex9849.cocktailpi.model.Category;
import net.alex9849.cocktailpi.model.Glass;
import net.alex9849.cocktailpi.model.gpio.GpioBoard;
import net.alex9849.cocktailpi.model.gpio.local.LocalGpioBoard;
import net.alex9849.cocktailpi.model.pump.DcPump;
import net.alex9849.cocktailpi.model.pump.Pump;
import net.alex9849.cocktailpi.model.pump.StepperPump;
import net.alex9849.cocktailpi.model.recipe.Recipe;
import net.alex9849.cocktailpi.model.system.settings.ReversePumpSettings;
import net.alex9849.cocktailpi.model.IngredientRestrictionLevel;
import net.alex9849.cocktailpi.model.recipe.ingredient.AddableIngredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.AutomatedIngredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.Ingredient;
import net.alex9849.cocktailpi.model.recipe.ingredient.IngredientGroup;
import net.alex9849.cocktailpi.model.user.ERole;
import net.alex9849.cocktailpi.model.user.User;
import net.alex9849.cocktailpi.payload.dto.category.CategoryDto;
import net.alex9849.cocktailpi.payload.dto.glass.GlassDto;
import net.alex9849.cocktailpi.payload.dto.recipe.RecipeDto;
import net.alex9849.cocktailpi.payload.dto.recipe.ingredient.IngredientDto;
import net.alex9849.cocktailpi.payload.dto.recipe.productionstep.AddIngredientsProductionStepDto;
import net.alex9849.cocktailpi.payload.dto.recipe.productionstep.ProductionStepDto;
import net.alex9849.cocktailpi.payload.dto.recipe.productionstep.ProductionStepIngredientDto;
import net.alex9849.cocktailpi.payload.dto.recipe.productionstep.WrittenInstructionProductionStepDto;
import net.alex9849.cocktailpi.payload.dto.system.settings.PowerLimitSettingsDto;
import net.alex9849.cocktailpi.service.*;
import net.alex9849.cocktailpi.service.pumps.PumpDataService;
import net.alex9849.cocktailpi.service.pumps.PumpMaintenanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Transactional
public class SeedDataInserter {
    /**
     * Demo mode: the ingredients on the first demo pumps (a group: its alphabetically first automated ingredient).
     * Chosen so that about ten seeded recipes (screwdriver, martinis, gin & juice, ...) can be made right away, and
     * a few more with one or two ingredients added by hand.
     */
    private static final List<String> DEMO_PUMP_INGREDIENTS = List.of("Vodka", "Dry Gin", "White Vermouth",
            "Orange Juice", "Pineapple Juice", "Grenadine Syrup");
    /** The users of this restriction level may use the alcoholic ingredients, all others only the non-alcoholic ones */
    private static final String ALCOHOL_RESTRICTION_LEVEL = "Alcohol";
    /** Demo mode: every pump uses this much power, the power limit lets 4 of them run at the same time */
    private static final int DEMO_PUMP_POWER_IN_MW = 6000;
    private static final int DEMO_POWER_LIMIT_IN_MW = 4 * DEMO_PUMP_POWER_IN_MW;
    /** Demo mode: the direction pin of the reverse pumping, the first pin after the ones of the demo pumps */
    private static final int DEMO_DIRECTION_PIN = 12;

    @Autowired
    private IngredientService ingredientService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private UserService userService;

    @Autowired
    private PumpDataService pumpService;

    @Autowired
    private GpioService gpioService;

    @Autowired
    private GlassService glassService;

    @Autowired
    private PumpMaintenanceService pumpMaintenanceService;

    @Autowired
    private PowerLimitService powerLimitService;

    @Autowired
    private IngredientRestrictionLevelService restrictionLevelService;

    Logger logger = LoggerFactory.getLogger(SeedDataInserter.class);

    @Value("${alex9849.app.demoMode}")
    private boolean isDemoMode;

    @Value("${alex9849.app.devMode}")
    private boolean isDevMode;

    public void migrate() throws Exception {
        if (!userService.getUsers().isEmpty()) {
            return;
        }
        logger.info("Inserting seed data into database...");

        User defaultUser = createDefaultUser();
        LocalGpioBoard gpioBoard = createLocalGpioBoard();
        Map<Long, Long> ingredientsOldIdToNewIdMap = this.migrateIngredients(createAlcoholRestrictionLevel());
        Map<Long, Long> categoriesOldIdToNewIdMap = this.migrateCategories();
        Map<Long, Long> glassesOldIdToNewIdMap = this.migrateGlasses();
        this.migrateRecipes(defaultUser, ingredientsOldIdToNewIdMap, categoriesOldIdToNewIdMap, glassesOldIdToNewIdMap);
        if (isDemoMode || isDevMode) {
            this.createDemoPumps(gpioBoard);
            if (isDemoMode) {
                this.setUpDemoPumps(gpioBoard);
            }
        }
        logger.info("Finished inserting seed data into database.");
    }

    private Map<Long, Long> migrateGlasses() throws IOException {
        Map<Long, Long> oldToNewIdMap = new HashMap<>();
        List<GlassDto.Duplex.Detailed> glassDtos = loadFromFile("/db/defaultdata/glasses.json", GlassDto.Duplex.Detailed.class);

        for (GlassDto.Duplex.Detailed glassDto : glassDtos) {
            Glass createdGlass = glassService.createGlass(glassService.fromDto(glassDto));
            oldToNewIdMap.put(glassDto.getId(), createdGlass.getId());
        }
        return oldToNewIdMap;
    }

    private User createDefaultUser() {
        User defaultUser = new User();
        defaultUser.setUsername("Admin");
        defaultUser.setPassword("123456");
        defaultUser.setAccountNonLocked(true);
        defaultUser.setAuthority(ERole.ROLE_SUPER_ADMIN);
        return userService.createUser(defaultUser);
    }

    public LocalGpioBoard createLocalGpioBoard() {
        LocalGpioBoard board = new LocalGpioBoard();
        board.setName("Local board");
        return (LocalGpioBoard) gpioService.createGpioBoard(board);
    }

    private long createAlcoholRestrictionLevel() {
        IngredientRestrictionLevel alcohol = new IngredientRestrictionLevel();
        alcohol.setName(ALCOHOL_RESTRICTION_LEVEL);
        return restrictionLevelService.create(alcohol).getId();
    }

    /** @param alcoholRestrictionLevelId the level of the alcoholic ingredients */
    private Map<Long, Long> migrateIngredients(long alcoholRestrictionLevelId) throws IOException {
        Map<Long, Long> oldToNewIdMap = new HashMap<>();
        Map<Long, Long> childParentRelation = new HashMap<>();
        List<IngredientDto.Response.Detailed> ingredientDtos = loadFromFile("/db/defaultdata/ingredients.json", IngredientDto.Response.Detailed.class);

        for (IngredientDto.Response.Detailed ingredientDto : ingredientDtos) {
            IngredientDto.Request.Create createDto = IngredientDto.Request.Create.fromDetailedDto(ingredientDto);
            if (createDto.getParentGroupId() != null) {
                Long parentGroupId = createDto.getParentGroupId();
                childParentRelation.put(ingredientDto.getId(), parentGroupId);
                createDto.setParentGroupId(null);
            }
            Ingredient ingredient = ingredientService.fromDto(createDto);
            if (ingredient instanceof AddableIngredient addableIngredient && addableIngredient.getAlcoholContent() > 0) {
                addableIngredient.setRestrictionLevelId(alcoholRestrictionLevelId);
            }
            Ingredient createdIngredient = ingredientService.createIngredient(ingredient);
            oldToNewIdMap.put(ingredientDto.getId(), createdIngredient.getId());

            InputStream ingredientImageStream = this.getClass().getResourceAsStream("/db/defaultdata/images/ingredients/" + createdIngredient.getName() + ".jpg");
            if (ingredientImageStream != null) {
                BufferedImage image = ImageIO.read(ingredientImageStream);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(image, "jpg", out);
                ingredientService.setImage(createdIngredient.getId(), out.toByteArray());
            }

        }
        for (Map.Entry<Long, Long> entry : childParentRelation.entrySet()) {
            Long child = oldToNewIdMap.get(entry.getKey());
            Long parent = oldToNewIdMap.get(entry.getValue());
            Ingredient ingredient = ingredientService.getIngredient(child);
            ingredient.setParentGroupId(parent);
            ingredientService.updateIngredient(ingredient);
        }
        return oldToNewIdMap;
    }

    private Map<Long, Long> migrateCategories() throws IOException {
        Map<Long, Long> oldToNewIdMap = new HashMap<>();
        List<CategoryDto.Duplex.Detailed> categoryDtos = loadFromFile("/db/defaultdata/categories.json", CategoryDto.Duplex.Detailed.class);

        for (CategoryDto.Duplex.Detailed categoryDto : categoryDtos) {
            CategoryDto.Request.Create createDto = new CategoryDto.Request.Create(categoryDto);
            Category createdCategory = categoryService.createCategory(categoryService.fromDto(createDto));
            oldToNewIdMap.put(categoryDto.getId(), createdCategory.getId());
        }
        return oldToNewIdMap;
    }

    private void createDemoPumps(GpioBoard gpioBoard) {
        DcPump dcPump = new DcPump();
        dcPump.setPumpedUp(false);
        dcPump.setFillingLevelInMl(3000);
        dcPump.setIsPowerStateHigh(false);
        dcPump.setTimePerClInMs(3000);
        dcPump.setTubeCapacityInMl(5.0);

        final int nrPumps = 8;
        final int nrDcPumps = 4;
        for (int i = 0; i < nrDcPumps; i++) {
            dcPump.setPin(gpioBoard.getPin(i));
            this.pumpService.createPump(dcPump);
        }

        StepperPump stepperPump = new StepperPump();
        stepperPump.setPumpedUp(false);
        stepperPump.setFillingLevelInMl(3000);
        stepperPump.setStepsPerCl(20);
        stepperPump.setAcceleration(10);
        stepperPump.setMaxStepsPerSecond(20);
        stepperPump.setTubeCapacityInMl(5.0);
        for (int i = nrDcPumps; i < nrPumps; i++) {
            stepperPump.setEnablePin(gpioBoard.getPin(nrDcPumps + ((i - nrDcPumps) * 2)));
            stepperPump.setStepPin(gpioBoard.getPin(nrDcPumps + ((i - nrDcPumps) * 2) + 1));
            this.pumpService.createPump(stepperPump);
        }
    }

    /**
     * Puts {@link #DEMO_PUMP_INGREDIENTS} on the first pumps (one full bottle each, pumped up and ready to order),
     * gives every pump a power consumption and enables the power limit and the reverse pumping.
     */
    private void setUpDemoPumps(GpioBoard gpioBoard) {
        List<Pump> pumps = pumpService.getAllPumps().stream().sorted(Comparator.comparingLong(Pump::getId)).toList();
        for (Pump pump : pumps) {
            pump.setPowerConsumption(DEMO_PUMP_POWER_IN_MW);
            pumpService.updatePump(pump);
        }
        PowerLimitSettingsDto.Duplex.Detailed powerLimit = new PowerLimitSettingsDto.Duplex.Detailed();
        powerLimit.setEnable(true);
        powerLimit.setLimit(DEMO_POWER_LIMIT_IN_MW);
        powerLimitService.setPowerLimit(powerLimit);

        ReversePumpSettings.Config reversePumping = new ReversePumpSettings.Config();
        reversePumping.setDirectorPin(gpioBoard.getPin(DEMO_DIRECTION_PIN));
        reversePumping.setOvershoot(20);
        reversePumping.setAutoPumpBackTimer(30);
        ReversePumpSettings reversePumpSettings = new ReversePumpSettings();
        reversePumpSettings.setEnable(true);
        reversePumpSettings.setSettings(reversePumping);
        pumpMaintenanceService.setReversePumpingSettings(reversePumpSettings);

        for (int i = 0; i < DEMO_PUMP_INGREDIENTS.size() && i < pumps.size(); i++) {
            Ingredient ingredient = ingredientService.getByName(DEMO_PUMP_INGREDIENTS.get(i));
            if (ingredient instanceof IngredientGroup group) {
                ingredient = group.getChildren().stream().filter(c -> c instanceof AutomatedIngredient)
                        .min(Comparator.comparing(Ingredient::getName)).orElse(null);
            }
            if (!(ingredient instanceof AutomatedIngredient automated)) {
                logger.warn("Demo pump ingredient {} not found", DEMO_PUMP_INGREDIENTS.get(i));
                continue;
            }
            Pump pump = pumps.get(i);
            pump.setCurrentIngredient(automated);
            pump.setFillingLevelInMl(automated.getBottleSize());
            pump.setPumpedUp(true);
            pumpService.updatePump(pump);
        }
    }

    private void migrateRecipes(User owner, Map<Long, Long> ingredientsOldIdToNewIdMap,
                                Map<Long, Long> categoriesOldIdToNewIdMap, Map<Long, Long> glassesOldIdToNewIdMap) throws IOException {
        List<RecipeDto.Response.Detailed> recipeDtos = loadFromFile("/db/defaultdata/recipes.json", RecipeDto.Response.Detailed.class);

        for (RecipeDto.Response.Detailed recipeDto : recipeDtos) {
            RecipeDto.Request.Create createDto = new RecipeDto.Request.Create(recipeDto);
            createDto.setOwnerId(owner.getId());
            createDto.setCategoryIds(createDto.getCategoryIds()
                    .stream().map(categoriesOldIdToNewIdMap::get)
                    .collect(Collectors.toSet()));
            if(createDto.getDefaultGlassId() != null) {
                createDto.setDefaultGlassId(glassesOldIdToNewIdMap.get(createDto.getDefaultGlassId()));
            }

            //Change IngredientIds
            for (ProductionStepDto.Request.Create pStep : createDto.getProductionSteps()) {
                if (pStep instanceof WrittenInstructionProductionStepDto.Request.Create) {
                    continue;
                }
                if (!(pStep instanceof AddIngredientsProductionStepDto.Request.Create)) {
                    throw new IllegalStateException("Unknown class type: " + pStep.getClass().getName());
                }
                AddIngredientsProductionStepDto.Request.Create aiPStep = (AddIngredientsProductionStepDto.Request.Create) pStep;
                for (ProductionStepIngredientDto.Request.Create ingredient : aiPStep.getStepIngredients()) {
                    ingredient.setIngredientId(ingredientsOldIdToNewIdMap.get(ingredient.getIngredientId()));
                }
            }
            Recipe recipe = recipeService.createRecipe(recipeService.fromDto(createDto));

            InputStream recipeImageStream = this.getClass().getResourceAsStream("/db/defaultdata/images/recipes/" + recipeDto.getNormalName() + ".jpg");
            if (recipeImageStream != null) {
                BufferedImage image = ImageIO.read(recipeImageStream);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(image, "jpg", out);
                recipeService.setImage(recipe.getId(), out.toByteArray());
            }


        }
    }

    private <T> List<T> loadFromFile(String path, Class<T> typeClass) throws IOException {
        InputStream recipeStream = this.getClass().getResourceAsStream(path);
        ObjectMapper mapper = JsonMapper.builderWithJackson2Defaults()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        CollectionType collectionType = mapper.getTypeFactory().constructCollectionType(List.class, typeClass);
        return mapper.readValue(recipeStream, collectionType);
    }
}

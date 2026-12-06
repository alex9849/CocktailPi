package net.alex9849.cocktailpi.model.recipe.ingredient;

public abstract class AddableIngredient extends Ingredient {
    private int alcoholContent;
    private boolean inBar;

    private boolean hasImage;
    private Double bottlePrice;
    /** null: available to everyone */
    private Long restrictionLevelId;

    public int getAlcoholContent() {
        return alcoholContent;
    }

    public void setAlcoholContent(int alcoholContent) {
        this.alcoholContent = alcoholContent;
    }

    @Override
    public boolean isInBar() {
        return this.inBar;
    }

    public void setInBar(boolean inBar) {
        this.inBar = inBar;
    }

    public boolean isHasImage() {
        return hasImage;
    }

    public void setHasImage(boolean hasImage) {
        this.hasImage = hasImage;
    }

    public Long getRestrictionLevelId() {
        return restrictionLevelId;
    }

    public void setRestrictionLevelId(Long restrictionLevelId) {
        this.restrictionLevelId = restrictionLevelId;
    }

    public Double getBottlePrice() {
        return bottlePrice;
    }

    public void setBottlePrice(Double bottlePrice) {
        this.bottlePrice = bottlePrice;
    }
}

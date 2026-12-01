package net.alex9849.cocktailpi.service.pumps.cocktailfactory.productionstepworker;

import net.alex9849.cocktailpi.model.recipe.productionstep.ProductionStep;
import net.alex9849.cocktailpi.service.pumps.cocktailfactory.CocktailFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractProductionStepWorker {
    private final CocktailFactory cocktailFactory;
    /** The production step this worker executes (null for pumping up). */
    private final ProductionStep productionStep;
    private final List<Consumer<StepProgress>> subscribers = new ArrayList<>();
    private boolean finished = false;
    private boolean started = false;
    private boolean cancelled = false;
    private Runnable onFinish = null;

    public AbstractProductionStepWorker(CocktailFactory cocktailFactory, ProductionStep productionStep) {
        this.cocktailFactory = cocktailFactory;
        this.productionStep = productionStep;
    }

    public ProductionStep getProductionStep() {
        return productionStep;
    }

    public AbstractProductionStepWorker subscribeToProgress(Consumer<StepProgress> progressInPercentConsumer) {
        this.subscribers.add(progressInPercentConsumer);
        return this;
    }

    protected void notifySubscribers() {
        for(Consumer<StepProgress> currConsumer : this.subscribers) {
            currConsumer.accept(getProgress());
        }
    }

    protected CocktailFactory getCocktailFactory() {
        return cocktailFactory;
    }

    public void start() {
        if(this.started) {
            throw new IllegalStateException("ProductionStepWorker has already been started!");
        }
        if(this.finished || this.cancelled) {
            throw new IllegalStateException("ProductionStepWorker has been canceled or finished!");
        }
        this.started = true;
    }

    public boolean cancel() {
        if(this.finished || this.cancelled) {
            return false;
        }
        this.cancelled = true;
        return true;
    }

    public abstract StepProgress getProgress();

    protected void setFinished() {
        if(this.finished || this.cancelled) {
            return;
        }
        this.finished = true;
        if(this.onFinish != null) {
            this.onFinish.run();
        }
    }

    public boolean isStarted() {
        return started;
    }

    public boolean isFinished() {
        return this.finished;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setOnFinishCallback(Runnable runnable) {
        this.onFinish = runnable;
    }
}

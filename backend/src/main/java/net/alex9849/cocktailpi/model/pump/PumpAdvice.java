package net.alex9849.cocktailpi.model.pump;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PumpAdvice {
    public enum Type {
        RUN, PUMP_UP, PUMP_DOWN, PUMP_ML, PUMP_TIME, PUMP_STEPS,
        // runs a pump with an empty tube until liquid arrives in the glass on the load cell
        MEASURE_TUBE
    }

    @NotNull
    private final Type type;
    @Min(1)
    private final long amount;

    // the pump tester sends this as body; Jackson 3 needs the creator and the parameter names spelled out
    @JsonCreator
    public PumpAdvice(@JsonProperty("type") Type type, @JsonProperty("amount") long amount) {
        this.type = type;
        this.amount = amount;
    }

    public Type getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }
}

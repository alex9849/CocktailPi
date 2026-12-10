package net.alex9849.cocktailpi.model.user;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

public record ConsumptionLimit(long ingredientId, Period period, int amountMl) {
    public enum Period {
        DAILY, WEEKLY, MONTHLY;

        public long start(long timestamp, ZoneId zone) {
            var date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate();
            date = switch (this) {
                case DAILY -> date;
                case WEEKLY -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                case MONTHLY -> date.withDayOfMonth(1);
            };
            return date.atStartOfDay(zone).toInstant().toEpochMilli();
        }
    }
}

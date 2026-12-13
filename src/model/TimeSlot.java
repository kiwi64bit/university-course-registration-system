package model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;

public record TimeSlot(DayOfWeek day, LocalTime startTime, LocalTime endTime) {
    private static final Map<String, DayOfWeek> DAY_MAP = Map.of(
            "Mon", DayOfWeek.MONDAY,
            "Tue", DayOfWeek.TUESDAY,
            "Wed", DayOfWeek.WEDNESDAY,
            "Thu", DayOfWeek.THURSDAY,
            "Fri", DayOfWeek.FRIDAY,
            "Sat", DayOfWeek.SATURDAY,
            "Sun", DayOfWeek.SUNDAY
    );

    public Duration duration() {
        return Duration.between(startTime, endTime);
    }

    public boolean overlaps(TimeSlot other) {
        return (
                this.day == other.day &&
                this.startTime.isBefore(other.endTime) &&
                other.startTime.isBefore(this.endTime)
        );
    }

    @Override
    public String toString() {
        return "%s %s-%s".formatted(
                day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                startTime.truncatedTo(ChronoUnit.MINUTES),
                endTime.truncatedTo(ChronoUnit.MINUTES)
        );
    }

    public static TimeSlot parse(String text) {
        String[] parts = text.split("[ -]+");
        DayOfWeek day = DAY_MAP.get(parts[0]);
        LocalTime startTime = LocalTime.parse(parts[1]);
        LocalTime endTime = LocalTime.parse(parts[2]);
        return new TimeSlot(day, startTime, endTime);
    }
}

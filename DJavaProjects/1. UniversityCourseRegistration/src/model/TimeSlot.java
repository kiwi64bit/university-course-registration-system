package model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

public record TimeSlot(DayOfWeek day, LocalTime startTime, LocalTime endTime) {

    public Duration duration() {
        return Duration.between(startTime, endTime);
    }

    public boolean overlaps(TimeSlot other) {
        return (this.day == other.day
                && this.startTime.isBefore(other.endTime)
                && other.startTime.isBefore(this.endTime));
    }
}

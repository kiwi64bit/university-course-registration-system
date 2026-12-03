package model;

public record Section(
        String sectionId,
        String courseCode,
        String lecturerId,
        int capacity,
        TimeSlot schedule
) {
}

package model;

import java.util.Map;

public final class ModelUtil {
    public static Map<String, String> userToMap(User user) {
        return Map.of(
                "id", user.id(),
                "fullName", user.fullName(),
                "username", user.username(),
                "password", user.password(),
                "role", user.role().name()
        );
    }

    public static User mapToUser(Map<String, String> map) {
        return new User(map.get("id"), map.get("fullName"), map.get("username"), map.get("password"), Role.valueOf(map.get("role")));
    }

    public static Map<String, String> courseToMap(Course course) {
        return Map.of(
                "code", course.code(),
                "title", course.title(),
                "lecturerId", course.lecturerId(),
                "creditHours", String.valueOf(course.creditHours())
        );
    }

    public static Course mapToCourse(Map<String, String> map) {
        return new Course(
                map.get("code"),
                map.get("title"),
                map.get("lecturerId"),
                Integer.parseInt(map.get("creditHours"))
        );
    }

    public static Map<String, String> sectionToMap(Section section) {
        return Map.of(
                "id", section.id(),
                "courseCode", section.courseCode(),
                "lecturerId", section.lecturerId(),
                "capacity", String.valueOf(section.capacity()),
                "timeSlot", section.timeSlot().toString()
        );
    }

    public static Section mapToSection(Map<String, String> map) {
        return new Section(
                map.get("id"),
                map.get("courseCode"),
                map.get("lecturerId"),
                Integer.parseInt(map.get("capacity")),
                TimeSlot.parse(map.get("timeSlot"))
        );
    }
}

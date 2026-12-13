package service.administration;

import model.*;
import repository.CsvTable;
import service.administration.exception.AdministrationException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class AdminService {
    private static final String USERS_TABLE = "users";
    private static final String COURSES_TABLE = "courses";
    private static final String SECTIONS_TABLE = "sections";

    private static final List<String> USERS_TABLE_HEADERS = List.of("id", "username", "password", "role");
    private static final List<String> COURSES_TABLE_HEADERS = List.of("code", "title", "creditHours");
    private static final List<String> SECTIONS_TABLE_HEADERS = List.of(
            "id",
            "courseCode",
            "lecturerId",
            "capacity",
            "timeSlot"
    );

    private final CsvTable usersTable;
    private final CsvTable coursesTable;
    private final CsvTable sectionsTable;

    public AdminService() throws IOException {
        usersTable = CsvTable.openOrCreate(USERS_TABLE, USERS_TABLE_HEADERS);
        coursesTable = CsvTable.openOrCreate(COURSES_TABLE, COURSES_TABLE_HEADERS);
        sectionsTable = CsvTable.openOrCreate(SECTIONS_TABLE, SECTIONS_TABLE_HEADERS);
    }

    // Users
    public void addUser(User user) {
        if (usersTable.hasRecord(user.id())) {
            throw new AdministrationException("User '%s' already exists.".formatted(user.id()));
        }
        usersTable.addRecord(userToMap(user));
        save(usersTable);
    }

    public void updateUser(User user) {
        if (!usersTable.hasRecord(user.id())) {
            throw new AdministrationException("User '%s' doesn't exist.".formatted(user.id()));
        }
        usersTable.updateRecord(user.id(), userToMap(user));
        save(usersTable);
    }

    public void deleteUser(String id) {
        usersTable.deleteRecord(id);
        save(usersTable);
    }

    public List<User> listUsers() {
        List<Map<String, String>> allRecords = usersTable.getRecords();
        return allRecords.stream().map(AdminService::mapToUser).toList();
    }

    public List<User> searchUsers(String query) {
        List<Map<String, String>> foundRecords = usersTable.find((
                record -> record.get("id").contains(query) ||
                          record.get("username").contains(query) ||
                          record.get("role").contains(query)
        ));
        return foundRecords.stream().map(AdminService::mapToUser).toList();
    }

    // Courses
    public void addCourse(Course course) {
        if (coursesTable.hasRecord(course.code())) {
            throw new AdministrationException("Course '%s' already exists.".formatted(course.code()));
        }
        coursesTable.addRecord(courseToMap(course));
        save(coursesTable);
    }

    public void updateCourse(Course course) {
        if (!coursesTable.hasRecord(course.code())) {
            throw new AdministrationException("Course '%s' doesn't exist.".formatted(course.code()));
        }
        coursesTable.updateRecord(course.code(), courseToMap(course));
        save(coursesTable);
    }

    public void deleteCourse(String id) {
        coursesTable.deleteRecord(id);
        save(coursesTable);
    }

    public List<Course> listCourses() {
        List<Map<String, String>> allRecords = coursesTable.getRecords();
        return allRecords.stream().map(AdminService::mapToCourse).toList();
    }

    public List<Course> searchCourses(String query) {
        List<Map<String, String>> foundRecords = coursesTable.find((
                record -> record.get("code").contains(query) ||
                          record.get("title").contains(query) ||
                          record.get("creditHours").contains(query)
        ));
        return foundRecords.stream().map(AdminService::mapToCourse).toList();
    }

    // Sections
    public void createSection(Section section) {
        if (sectionsTable.hasRecord(section.id())) {
            throw new AdministrationException("Section '%s' already exists.".formatted(section.id()));
        }
        sectionsTable.addRecord(sectionToMap(section));
        save(sectionsTable);
    }

    public void deleteSection(String id) {
        sectionsTable.deleteRecord(id);
        save(sectionsTable);
    }

    public List<Section> listSections() {
        List<Map<String, String>> allRecords = sectionsTable.getRecords();
        return allRecords.stream().map(AdminService::mapToSection).toList();
    }

    public void assignLecturer(String sectionId, String lecturerId) {
        if (!sectionsTable.hasRecord(sectionId)) {
            throw new AdministrationException("Section '%s' doesn't exist.".formatted(sectionId));
        }

        Section section = mapToSection(sectionsTable.getRecord(sectionId));
        Section newSection = new Section(
                section.id(),
                section.courseCode(),
                lecturerId,
                section.capacity(),
                section.timeSlot()
        );
        sectionsTable.updateRecord(sectionId, sectionToMap(newSection));
        save(sectionsTable);
    }

    public void setMaxCapacity(String sectionId, int capacity) {
        if (!sectionsTable.hasRecord(sectionId)) {
            throw new AdministrationException("Section '%s' doesn't exist.".formatted(sectionId));
        }

        Section section = mapToSection(sectionsTable.getRecord(sectionId));
        Section newSection = new Section(
                section.id(),
                section.courseCode(),
                section.lecturerId(),
                capacity,
                section.timeSlot()
        );
        sectionsTable.updateRecord(sectionId, sectionToMap(newSection));
        save(sectionsTable);
    }

    private static Map<String, String> userToMap(User user) {
        return Map.of(
                "id", user.id(),
                "username", user.username(),
                "password", user.password(),
                "role", user.role().toString()
        );
    }

    private static User mapToUser(Map<String, String> map) {
        return new User(map.get("id"), map.get("username"), map.get("password"), Role.valueOf(map.get("role")));
    }

    private static Map<String, String> courseToMap(Course course) {
        return Map.of(
                "code", course.code(),
                "title", course.title(),
                "creditHours", String.valueOf(course.creditHours())
        );
    }

    private static Course mapToCourse(Map<String, String> map) {
        return new Course(map.get("code"), map.get("title"), Integer.parseInt(map.get("creditHours")));
    }

    private static Map<String, String> sectionToMap(Section section) {
        return Map.of(
                "id", section.id(),
                "courseCode", section.courseCode(),
                "lecturerId", section.lecturerId(),
                "capacity", String.valueOf(section.capacity()),
                "timeSlot", section.timeSlot().toString()
        );
    }

    private static Section mapToSection(Map<String, String> map) {
        return new Section(
                map.get("id"),
                map.get("courseCode"),
                map.get("lecturerId"),
                Integer.parseInt(map.get("capacity")),
                TimeSlot.parse(map.get("timeSlot"))
        );
    }

    private static void save(CsvTable table) {
        try {
            table.save();
        } catch (IOException e) {
            throw new AdministrationException("Unable to save table: " + e.getMessage(), e);
        }
    }
}

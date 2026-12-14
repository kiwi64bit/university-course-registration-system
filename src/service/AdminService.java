package service;

import model.*;
import repository.CsvTable;
import service.exception.AdministrationException;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminService {
    private final CsvTable usersTable;
    private final CsvTable coursesTable;
    private final CsvTable sectionsTable;

    public AdminService(CsvTable usersTable, CsvTable coursesTable, CsvTable sectionsTable) {
        this.usersTable = usersTable;
        this.coursesTable = coursesTable;
        this.sectionsTable = sectionsTable;
    }

    // Users
    public void addUser(User user) {
        if (usersTable.hasRecord(user.id())) {
            throw new AdministrationException("User '%s' already exists.".formatted(user.id()));
        }
        usersTable.addRecord(ModelUtil.userToMap(user));
        save(usersTable);
    }

    public void updateUser(User user) {
        if (!usersTable.hasRecord(user.id())) {
            throw new AdministrationException("User '%s' doesn't exist.".formatted(user.id()));
        }
        usersTable.updateRecord(user.id(), ModelUtil.userToMap(user));
        save(usersTable);
    }

    public void deleteUser(String id) {
        usersTable.deleteRecord(id);
        save(usersTable);
    }

    public List<User> listUsers() {
        List<Map<String, String>> allRecords = usersTable.getRecords();
        return allRecords.stream().map(ModelUtil::mapToUser).toList();
    }

    public List<User> searchUsers(String query) {
        List<Map<String, String>> foundRecords = usersTable.find((
                record -> record.get("id").contains(query) ||
                          record.get("username").contains(query) ||
                          record.get("fullName").contains(query) ||
                          record.get("role").contains(query)
        ));
        return foundRecords.stream().map(ModelUtil::mapToUser).toList();
    }

    // Courses
    public void addCourse(Course course) {
        if (coursesTable.hasRecord(course.code())) {
            throw new AdministrationException("Course '%s' already exists.".formatted(course.code()));
        }
        coursesTable.addRecord(ModelUtil.courseToMap(course));
        save(coursesTable);
    }

    public void updateCourse(Course course) {
        if (!coursesTable.hasRecord(course.code())) {
            throw new AdministrationException("Course '%s' doesn't exist.".formatted(course.code()));
        }
        coursesTable.updateRecord(course.code(), ModelUtil.courseToMap(course));
        save(coursesTable);
    }

    public void deleteCourse(String id) {
        coursesTable.deleteRecord(id);
        save(coursesTable);
    }

    public List<Course> listCourses() {
        List<Map<String, String>> allRecords = coursesTable.getRecords();
        return allRecords.stream().map(ModelUtil::mapToCourse).toList();
    }

    public List<Course> searchCourses(String query) {
        List<Map<String, String>> foundRecords = coursesTable.find((
                record -> record.get("code").contains(query) ||
                          record.get("title").contains(query) ||
                          record.get("creditHours").contains(query)
        ));
        return foundRecords.stream().map(ModelUtil::mapToCourse).toList();
    }

    // Sections
    public void createSection(Section section) {
        if (sectionsTable.hasRecord(section.id())) {
            throw new AdministrationException("Section '%s' already exists.".formatted(section.id()));
        }
        sectionsTable.addRecord(ModelUtil.sectionToMap(section));
        save(sectionsTable);
    }

    public void deleteSection(String id) {
        sectionsTable.deleteRecord(id);
        save(sectionsTable);
    }

    public List<Section> listSections() {
        List<Map<String, String>> allRecords = sectionsTable.getRecords();
        return allRecords.stream().map(ModelUtil::mapToSection).toList();
    }

    public void assignLecturer(String sectionId, String lecturerId) {
        if (!sectionsTable.hasRecord(sectionId)) {
            throw new AdministrationException("Section '%s' doesn't exist.".formatted(sectionId));
        }

        Map<String, String> section = sectionsTable.getRecord(sectionId);
        Map<String, String> updatedSection = new HashMap<>(section);
        updatedSection.put("lecturerId", lecturerId);
        sectionsTable.updateRecord(sectionId, updatedSection);
        save(sectionsTable);
    }

    public void setMaxCapacity(String sectionId, int capacity) {
        if (!sectionsTable.hasRecord(sectionId)) {
            throw new AdministrationException("Section '%s' doesn't exist.".formatted(sectionId));
        }

        Map<String, String> section = sectionsTable.getRecord(sectionId);
        Map<String, String> updatedSection = new HashMap<>(section);
        updatedSection.put("capacity", String.valueOf(capacity));
        sectionsTable.updateRecord(sectionId, updatedSection);
        save(sectionsTable);
    }

    private static void save(CsvTable table) {
        try {
            table.save();
        } catch (IOException e) {
            throw new AdministrationException("Unable to save table: " + e.getMessage(), e);
        }
    }
}

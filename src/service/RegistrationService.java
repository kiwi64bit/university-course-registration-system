package service;

import repository.CsvTable;

import model.*;
import service.exception.RegistrationException;

import java.io.IOException;
import java.util.List;
import java.util.Map;


public class RegistrationService {
    private final CsvTable registeredCoursesTable;
    private final CsvTable registeredSectionsTable;
    private final CsvTable sectionsTable;
    private final CsvTable coursesTable;

    public RegistrationService(
            CsvTable registeredCoursesTable,
            CsvTable registeredSectionsTable,
            CsvTable sectionsTable,
            CsvTable coursesTable
    ) {
        this.registeredCoursesTable = registeredCoursesTable;
        this.registeredSectionsTable = registeredSectionsTable;
        this.sectionsTable = sectionsTable;
        this.coursesTable = coursesTable;
    }

    public List<Course> listAvailableCourses() {
        List<Map<String, String>> availableCourses = coursesTable.getRecords();
        return availableCourses.stream().map(ModelUtil::mapToCourse).toList();
    }

    public List<Section> listAvailableSections() {
        List<Map<String, String>> availableSections = sectionsTable.getRecords();
        return availableSections.stream().map(ModelUtil::mapToSection).toList();
    }

    public List<Course> listRegisteredCourses(String studentId) {
        List<Map<String, String>> registeredCourses = registeredCoursesTable.find((
                row -> studentId.equals(row.get("studentId"))
        ));
        return registeredCourses.stream().map(reg -> coursesTable.getRecord(reg.get("courseCode"))).map(ModelUtil::mapToCourse).toList();
    }

    public List<Section> listRegisteredSections(String studentId) {
        List<Map<String, String>> registeredSections = registeredSectionsTable.find((
                row -> studentId.equals(row.get("studentId"))
        ));
        return registeredSections.stream().map(reg -> sectionsTable.getRecord(reg.get("sectionId"))).map(ModelUtil::mapToSection).toList();
    }

    public int getTotalRegisteredCredits(String studentId) {
        return listRegisteredCourses(studentId).stream().mapToInt(Course::creditHours).sum();
    }

    public void registerCourse(String studentId, String courseCode) {
        String registrationID = buildRegistrationId(studentId, courseCode);
        if (registeredCoursesTable.hasRecord(registrationID)) {
            throw new RegistrationException("'%s' is already registered.".formatted(courseCode));
        }
        registeredCoursesTable.addRecord(Map.of(
                "id",
                registrationID,
                "studentId",
                studentId,
                "courseCode",
                courseCode
        ));

        save(registeredCoursesTable);
    }

    public void withdrawCourse(String studentId, String courseCode) {
        String registrationID = buildRegistrationId(studentId, courseCode);

        // withdraw sections related to the course
        List<Map<String, String>> registeredSections = registeredSectionsTable.find(row -> {
            if (!studentId.equals(row.get("studentId"))) {
                return false;
            }
            String sectionId = row.get("sectionId");
            Map<String, String> section = sectionsTable.getRecord(sectionId);
            return section != null && courseCode.equals(section.get("courseCode"));
        });

        for (Map<String, String> row : registeredSections) {
            registeredSectionsTable.deleteRecord(row.get("id"));
        }

        registeredCoursesTable.deleteRecord(registrationID);
        save(registeredSectionsTable);
        save(registeredCoursesTable);
    }

    public void registerSection(String studentId, String sectionId) {
        String id = buildRegistrationId(studentId, sectionId);

        // the student did not register this section before
        if (registeredSectionsTable.hasRecord(id)) {
            throw new RegistrationException("'%s' is already registered.".formatted(sectionId));
        }
        // the section exists
        if (!sectionsTable.hasRecord(sectionId)) {
            throw new RegistrationException("Section '%s' doesn't exists".formatted(sectionId));
        }

        // the data of this section
        Map<String, String> section = sectionsTable.getRecord(sectionId);

        // the student is enrolled in the course
        String courseCode = section.get("courseCode");
        boolean isEnrolled = !registeredCoursesTable.find(row -> studentId.equals(row.get("studentId")) &&
                                                                 courseCode.equals(row.get("courseCode"))).isEmpty();
        if (!isEnrolled) {
            throw new RegistrationException("You must be registered in '%s' course first.".formatted(courseCode));
        }

        List<Map<String, String>> sameCourseSections = registeredSectionsTable.find(row -> {
            if (!studentId.equals(row.get("studentId"))) {
                return false;
            }
            Map<String, String> registeredSection = sectionsTable.getRecord(row.get("sectionId"));
            return courseCode.equals(registeredSection.get("courseCode"));
        });
        if (!sameCourseSections.isEmpty()) {
            throw new RegistrationException("You are already registered in a section for course '%s'.".formatted(
                    courseCode));
        }

        int capacity = Integer.parseInt(section.get("capacity"));
        TimeSlot timeSlot = TimeSlot.parse(section.get("timeSlot"));

        // the number of registered students is less than its capacity
        List<Map<String, String>> sectionRegistrations =
                registeredSectionsTable.find(row -> row.get("sectionId").equals(
                sectionId));
        if (sectionRegistrations.size() >= capacity) {
            throw new RegistrationException("Section '%s' is full.".formatted(sectionId));
        }

        // the time of this section does not overlap with the student's other sections
        List<Map<String, String>> studentRegistrations = registeredSectionsTable.find(row -> (
                row.get("studentId").equals(studentId)
        ));
        for (Map<String, String> row : studentRegistrations) {
            String registeredSectionId = row.get("sectionId");
            Map<String, String> registeredSection = sectionsTable.getRecord(registeredSectionId);
            if (TimeSlot.parse(registeredSection.get("timeSlot")).overlaps(timeSlot)) {
                throw new RegistrationException("Schedule conflict with section '%s'.".formatted(row.get("sectionId")));
            }
        }

        registeredSectionsTable.addRecord(Map.of("id", id, "studentId", studentId, "sectionId", sectionId));
        save(registeredSectionsTable);
    }

    // deletes the row of this student from registeredSections if he is registered in this section
    public void withdrawSection(String studentId, String sectionId) throws RegistrationException {
        String registrationID = buildRegistrationId(studentId, sectionId);
        registeredSectionsTable.deleteRecord(registrationID);
        save(registeredSectionsTable);
    }

    private static String buildRegistrationId(String studentId, String targetId) {
        return "REG_" + studentId + "_" + targetId;
    }

    private static void save(CsvTable table) {
        try {
            table.save();
        } catch (IOException e) {
            throw new RegistrationException("Unable to save table: " + e.getMessage(), e);
        }
    }
}
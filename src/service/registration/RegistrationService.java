package service.registration;

import repository.CsvTable;

import model.*;
import service.registration.exception.RegistrationException;

import java.io.IOException;
import java.util.List;
import java.util.Map;


public class RegistrationService {
    // tables names
    private static final String REGISTERED_COURSES_TABLE = "registeredCourses";
    private static final String REGISTERED_SECTIONS_TABLE = "registeredSections";
    private static final String SECTIONS_TABLE = "sections";

    // column names, column id is the primary key
    private static final List<String> REGISTERED_COURSES_HEADERS = List.of("id", "studentId", "courseCode");
    private static final List<String> REGISTERED_SECTIONS_HEADERS = List.of("id", "studentId", "sectionId");

    private final CsvTable registeredCoursesTable;
    private final CsvTable registeredSectionsTable;
    private final CsvTable sectionsTable;

    public RegistrationService() throws IOException {
        registeredCoursesTable = CsvTable.openOrCreate(REGISTERED_COURSES_TABLE, REGISTERED_COURSES_HEADERS);
        registeredSectionsTable = CsvTable.openOrCreate(REGISTERED_SECTIONS_TABLE, REGISTERED_SECTIONS_HEADERS);
        sectionsTable = CsvTable.open(SECTIONS_TABLE);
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
        if (!registeredCoursesTable.deleteRecord(registrationID)) {
            throw new RegistrationException("You are not registered in '%s'.".formatted(courseCode));
        }

        save(registeredCoursesTable);
    }

    public void registerSection(String studentId, String sectionId) {
        String registrationID = buildRegistrationId(studentId, sectionId);

        // the student did not register this section before
        if (registeredSectionsTable.hasRecord(registrationID)) {
            throw new RegistrationException("'%s' is already registered.".formatted(sectionId));
        }

        // the data of this section
        Map<String, String> section = sectionsTable.getRecord(sectionId);
        int capacity = Integer.parseInt(section.get("capacity"));
        TimeSlot newSlot = TimeSlot.parse(section.get("timeslot"));

        // the number of registered students is less than its capacity
        List<Map<String, String>> sectionRegistrations = registeredSectionsTable.find(row -> row.get("sectionId").equals(
                sectionId));
        if (sectionRegistrations.size() >= capacity) {
            throw new RegistrationException("Section " + sectionId + " is full.");
        }

        // the time of this section does not overlap with the student's other sections
        List<Map<String, String>> studentRegistrations = registeredSectionsTable.find(row -> row.get("sectionId").equals(
                sectionId));
        for (Map<String, String> row : studentRegistrations) {
            if (TimeSlot.parse(row.get("timeslot")).overlaps(newSlot)) {
                throw new RegistrationException("Schedule conflict with section '%s'.".formatted(row.get("sectionId")));
            }
        }

        registeredSectionsTable.addRecord(Map.of(
                "registrationID",
                registrationID,
                "studentId",
                studentId,
                "studentName",
                "",
                "sectionId",
                sectionId,
                "day",
                section.get("day"),
                "startTime",
                section.get("startTime"),
                "endTime",
                section.get("endTime")
        ));
        save(registeredCoursesTable);
    }

    // deletes the row of this student from registeredSections if he is registered in this section
    public void withdrawSection(String studentId, String sectionId) throws RegistrationException {
        String registrationID = buildRegistrationId(studentId, sectionId);
        registeredSectionsTable.deleteRecord(registrationID);
        save(registeredCoursesTable);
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
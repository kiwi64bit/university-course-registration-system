package service;

import repository.CsvTable;
import repository.exception.NoSuchTableException;

import model.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public class RegistrationService {

    //for errors
    public static class RegistrationException extends Exception {
        public RegistrationException(String message) {
            super(message);
        }
    }

    //table names each one is a csv file inside the tablesfolder
    private static final String COURSES_TABLE = "registeredCourses";
    private static final String SECTIONS_TABLE = "registeredSections";

    //the table that has the data of all the sections
    private static final String ALL_SECTIONS_TABLE = "sections";

    //column names , column registerationID is the primary key
    private static final List<String> COURSES_HEADERS =
            List.of("registerationID", "studentId", "studentName", "courseCode", "registeredOn");
    private static final List<String> SECTIONS_HEADERS =
            List.of("registerationID", "studentId", "studentName", "sectionId", "day", "startTime", "endTime");

    private final CsvTable registeredCourses;
    private final CsvTable registeredSections;
    private final Path directory;

    public RegistrationService(Path directory) throws IOException {
        this.directory = directory;
        registeredCourses = openOrCreate(COURSES_TABLE, directory, COURSES_HEADERS);
        registeredSections = openOrCreate(SECTIONS_TABLE, directory, SECTIONS_HEADERS);
    }

    //opens the table if its file exists otherwise creates it with the given columns
    private static CsvTable openOrCreate(String name, Path directory, List<String> headers) throws IOException {
        try {
            return CsvTable.open(name, directory);
        } catch (NoSuchTableException e) {
            return CsvTable.create(name, directory, headers);
        }
    }
    //adds a new row to registeredCourses if the student did not register this course before
    public void registerCourse(UUID studentId, String courseCode) throws RegistrationException {
        String registerationID = studentId + "_" + courseCode;
        if (registeredCourses.containsRecord(registerationID)) {
            throw new RegistrationException("You are already registered in " + courseCode + ".");
        }
        registeredCourses.addRecord(Map.of(
                "registerationID", registerationID,
                "studentId", studentId.toString(),
                "studentName", "",
                "courseCode", courseCode,
                "registeredOn", LocalDateTime.now()
                        .truncatedTo(ChronoUnit.SECONDS)
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
        save(registeredCourses);

    }

    //adds a new row to registeredSections when all the conditions are met
    public void registerSection(UUID studentId, String sectionId) throws RegistrationException {
        String registerationID = studentId + "_" + sectionId;

        //1-the student did not register this section before
        if (registeredSections.containsRecord(registerationID)) {
            throw new RegistrationException("You are already registered in section " + sectionId + ".");
        }

        //the data of this section
        Map<String, String> section = findSection(sectionId);
        int capacity = Integer.parseInt(section.get("capacity"));
        TimeSlot newSlot = slotOf(section);

        //2-the number of times this section appears in registeredSections is less than its capacity
        int registeredCount = registeredSections.find(row -> row.get("sectionId").equals(sectionId)).size();
        if (registeredCount >= capacity) {
            throw new RegistrationException("Section " + sectionId + " is full.");
        }

        //2-the time of this section does not overlap with the student's other sections
        for (Map<String, String> row : registeredSections.find(r -> r.get("studentId").equals(studentId.toString()))) {
            if (slotOf(row).overlaps(newSlot)) {
                throw new RegistrationException("Schedule conflict with section " + row.get("sectionId") + ".");
            }
        }

        registeredSections.addRecord(Map.of(
                "registerationID", registerationID,
                "studentId", studentId.toString(),
                "studentName", "",
                "sectionId", sectionId,
                "day", section.get("day"),
                "startTime", section.get("startTime"),
                "endTime", section.get("endTime")));
        save(registeredSections);
    }

    //deletes the row of this student from registeredCourses ony if he is registered in this course
    public void withdrawCourse(UUID studentId, String courseCode) throws RegistrationException {
        String registerationID = studentId + "_" + courseCode;
        if (!registeredCourses.deleteRecord(registerationID)) {
            throw new RegistrationException("You are not registered in " + courseCode + ".");
        }
        save(registeredCourses);
    }

    //deletes the row of this student from registeredSections if he is registered in this section
    public void withdrawSection(UUID studentId, String sectionId) throws RegistrationException {
        String registerationID = studentId + "_" + sectionId;
        if (!registeredSections.deleteRecord(registerationID)) {
            throw new RegistrationException("You are not registered in section " + sectionId + ".");
        }
        save(registeredSections);
    }

    //finds the row of the section in the sections table
    private Map<String, String> findSection(String sectionId) throws RegistrationException {
        try {
            CsvTable sections = CsvTable.open(ALL_SECTIONS_TABLE, directory);
            List<Map<String, String>> found = sections.find(row -> row.get("sectionId").equals(sectionId));
            if (found.isEmpty()) {
                throw new RegistrationException("Section " + sectionId + " was not found.");
            }
            return found.get(0);
        } catch (NoSuchTableException e) {
            throw new RegistrationException("The sections table does not exist yet.");
        } catch (IOException e) {
            throw new RegistrationException("Could not read the sections table: " + e.getMessage());
        }
    }
    //builds a TimeSlot from a row that has day , startTime , endTime
    private TimeSlot slotOf(Map<String, String> row) {
        return new TimeSlot(
                DayOfWeek.valueOf(row.get("day")),
                LocalTime.parse(row.get("startTime")),
                LocalTime.parse(row.get("endTime")));
    }
    //saves the changes
    private void save(CsvTable table) throws RegistrationException {
        try {
            table.save();
        } catch (IOException e) {
            throw new RegistrationException("Could not save the registration: " + e.getMessage());
        }
    }
}
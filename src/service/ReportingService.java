package service;

import model.Role;
import repository.CsvTable;

import java.util.*;

public class ReportingService {

    private final CsvTable usersTable;
    private final CsvTable coursesTable;
    private final CsvTable sectionsTable;
    private final CsvTable registeredCoursesTable;
    private final CsvTable registeredSectionsTable;

    public record StudentEnrollmentRow(
            String studentId,
            String username,
            String fullName,
            int registeredCourses,
            int registeredSections
    ) {
    }

    public record CourseEnrollmentRow(
            String courseCode,
            String courseTitle,
            String lecturerId,
            int creditHours,
            int registeredStudents,
            int sectionsCount
    ) {
    }

    public record SectionCapacityRow(
            String sectionId,
            String courseCode,
            String lecturerId,
            String timeSlot,
            int capacity,
            int registeredStudents,
            int availableSeats
    ) {
    }

    public ReportingService(
            CsvTable usersTable,
            CsvTable coursesTable,
            CsvTable sectionsTable,
            CsvTable registeredCoursesTable,
            CsvTable registeredSectionsTable
    ) {
        this.usersTable = usersTable;
        this.coursesTable = coursesTable;
        this.sectionsTable = sectionsTable;
        this.registeredCoursesTable = registeredCoursesTable;
        this.registeredSectionsTable = registeredSectionsTable;
    }

    public List<StudentEnrollmentRow> getRegisteredStudentsReport() {
        Map<String, Integer> courseCounts = countBy(registeredCoursesTable, "studentId");
        Map<String, Integer> sectionCounts = countBy(registeredSectionsTable, "studentId");

        List<Map<String, String>> students = usersTable.find(row -> Role.STUDENT.name().equalsIgnoreCase(row.get("role")));

        List<StudentEnrollmentRow> rows = new ArrayList<>(students.size());
        for (Map<String, String> row : students) {
            String id = safe(row.get("id"));
            String username = safe(row.get("username"));
            String fullName = safe(row.get("fullName"));
            if (fullName.isBlank()) {
                fullName = username;
            }
            rows.add(new StudentEnrollmentRow(
                    id,
                    username,
                    fullName,
                    courseCounts.getOrDefault(id, 0),
                    sectionCounts.getOrDefault(id, 0)
            ));
        }

        rows.sort(Comparator.comparing(StudentEnrollmentRow::studentId));
        return rows;
    }

    public List<CourseEnrollmentRow> getCourseEnrollmentReport() {
        Map<String, Integer> enrollmentCounts = countBy(registeredCoursesTable, "courseCode");
        Map<String, Integer> sectionCounts = countBy(sectionsTable, "courseCode");

        List<Map<String, String>> courses = coursesTable.getRecords();
        List<CourseEnrollmentRow> rows = new ArrayList<>(courses.size());

        for (Map<String, String> row : courses) {
            String code = safe(row.get("code"));
            rows.add(new CourseEnrollmentRow(
                    code,
                    safe(row.get("title")),
                    safe(row.get("lecturerId")),
                    parseNonNegativeInt(row.get("creditHours")),
                    enrollmentCounts.getOrDefault(code, 0),
                    sectionCounts.getOrDefault(code, 0)
            ));
        }

        rows.sort(Comparator.comparing(CourseEnrollmentRow::courseCode));
        return rows;
    }

    public List<SectionCapacityRow> getSectionCapacityReport() {
        Map<String, Integer> registeredCounts = countBy(registeredSectionsTable, "sectionId");

        List<Map<String, String>> sections = sectionsTable.getRecords();
        List<SectionCapacityRow> rows = new ArrayList<>(sections.size());

        for (Map<String, String> row : sections) {
            String sectionId = safe(row.get("id"));
            int capacity = parseNonNegativeInt(row.get("capacity"));
            int registered = registeredCounts.getOrDefault(sectionId, 0);
            int available = Math.max(0, capacity - registered);

            rows.add(new SectionCapacityRow(
                    sectionId,
                    safe(row.get("courseCode")),
                    safe(row.get("lecturerId")),
                    safe(row.get("timeSlot")),
                    capacity,
                    registered,
                    available
            ));
        }

        rows.sort(Comparator.comparing(SectionCapacityRow::sectionId));
        return rows;
    }

    private Map<String, Integer> countBy(CsvTable table, String keyColumn) {
        if (table == null) {
            return Map.of();
        }
        Map<String, Integer> counts = new HashMap<>();
        for (Map<String, String> row : table.getRecords()) {
            String key = safe(row.get(keyColumn));
            if (!key.isEmpty()) {
                counts.merge(key, 1, Integer::sum);
            }
        }
        return counts;
    }

    private int parseNonNegativeInt(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(value.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
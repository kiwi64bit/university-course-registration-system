package service;

import model.Course;
import model.ModelUtil;
import model.Section;
import model.User;
import repository.CsvTable;

import java.util.List;
import java.util.Map;

public class LecturerService {
    private final CsvTable usersTable;
    private final CsvTable sectionsTable;
    private final CsvTable coursesTable;
    private final CsvTable registeredSectionsTable;
    private final CsvTable registeredCoursesTable;

    public LecturerService(
            CsvTable usersTable,
            CsvTable sectionsTable,
            CsvTable coursesTable,
            CsvTable registeredSectionsTable,
            CsvTable registeredCoursesTable
    ) {
        this.usersTable = usersTable;
        this.sectionsTable = sectionsTable;
        this.coursesTable = coursesTable;
        this.registeredSectionsTable = registeredSectionsTable;
        this.registeredCoursesTable = registeredCoursesTable;
    }

    public List<Course> getAssignedCourses(String lecturerId) {
        List<Map<String, String>> assignedCourses = coursesTable.find(row -> lecturerId.equals(row.get("lecturerId")));
        return assignedCourses.stream().map(ModelUtil::mapToCourse).toList();
    }

    public List<Section> getAssignedSections(String lecturerId) {
        List<Map<String, String>> assignedCourses = sectionsTable.find(row -> lecturerId.equals(row.get("lecturerId")));
        return assignedCourses.stream().map(ModelUtil::mapToSection).toList();
    }

    public List<User> getRegisteredStudentsInCourse(String courseCode) {
        List<Map<String, String>> registrations = registeredCoursesTable.find((
                row -> courseCode.equals(row.get("courseCode"))
        ));
        List<String> studentIds = registrations.stream().map(row -> row.get("studentId")).toList();
        List<Map<String, String>> students = usersTable.find(row -> studentIds.contains(row.get("id")));
        return students.stream().map(ModelUtil::mapToUser).toList();
    }

    public List<User> getRegisteredStudentsInSection(String sectionId) {
        List<Map<String, String>> registrations = registeredSectionsTable.find((
                row -> sectionId.equals(row.get("sectionId"))
        ));
        List<String> studentIds = registrations.stream().map(row -> row.get("studentId")).toList();
        List<Map<String, String>> students = usersTable.find(row -> studentIds.contains(row.get("id")));
        return students.stream().map(ModelUtil::mapToUser).toList();
    }
}

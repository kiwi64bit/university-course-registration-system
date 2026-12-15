import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

import gui.AdminFrame;
import gui.LecturerFrame;
import gui.StudentFrame;
import gui.auth.LoginPanel;

import repository.CsvTable;
import service.AdminService;
import service.AuthService;
import service.RegistrationService;
import service.ReportingService;
import service.exception.AuthException;

public class Main {
    private static final String LOGIN_CARD = "Login";
    private static final String WORKSPACE_CARD = "Workspace";

    public static void main(String[] args) throws IOException {
        CsvTable usersTable = CsvTable.openOrCreate("users", List.of("id", "username", "fullName", "password", "role"));
        CsvTable coursesTable = CsvTable.openOrCreate("courses", List.of("code", "title", "lecturerId", "creditHours"));
        CsvTable sectionsTable = CsvTable.openOrCreate(
                "sections",
                List.of("id", "courseCode", "lecturerId", "capacity", "timeSlot")
        );
        CsvTable registeredCoursesTable = CsvTable.openOrCreate(
                "registeredCourses",
                List.of("id", "studentId", "courseCode")
        );
        CsvTable registeredSectionsTable = CsvTable.openOrCreate(
                "registeredSections",
                List.of("id", "studentId", "sectionId")
        );

        AuthService authService = new AuthService(usersTable);
        AdminService adminService = new AdminService(usersTable, coursesTable, sectionsTable);
        RegistrationService registrationService = new RegistrationService(
                registeredCoursesTable,
                registeredSectionsTable,
                sectionsTable,
                coursesTable
        );
        ReportingService reportingService = new ReportingService(
                usersTable,
                coursesTable,
                sectionsTable,
                registeredCoursesTable,
                registeredSectionsTable
        );

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("University Course Registration System");
            frame.setSize(1200, 750);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            CardLayout mainLayout = new CardLayout();
            JPanel mainPanel = new JPanel(mainLayout);

            LoginPanel loginPanel = new LoginPanel();
            mainPanel.add(loginPanel, LOGIN_CARD);

            Runnable onLogout = () -> {
                authService.logout();
                removeWorkspace(mainPanel);
                mainLayout.show(mainPanel, LOGIN_CARD);
                mainPanel.revalidate();
                mainPanel.repaint();
            };

            loginPanel.setLoginListener((username, password) -> {
                try {
                    authService.login(username, password);
                } catch (AuthException e) {
                    JOptionPane.showMessageDialog(
                            frame,
                            e.getMessage(),
                            "Invalid credentials",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                if (authService.getCurrentUser() == null) {
                    return;
                }

                JPanel workspace = switch (authService.getCurrentUser().role()) {
                    case ADMIN -> new AdminFrame(authService, adminService, reportingService, onLogout);
                    case LECTURER -> new LecturerFrame(authService, registrationService, reportingService, onLogout);
                    case STUDENT -> new StudentFrame(authService, registrationService, onLogout);
                };

                removeWorkspace(mainPanel);
                mainPanel.add(workspace, WORKSPACE_CARD);
                mainLayout.show(mainPanel, WORKSPACE_CARD);
                mainPanel.revalidate();
                mainPanel.repaint();
            });

            frame.add(mainPanel);
            frame.setVisible(true);
        });
    }

    private static void removeWorkspace(JPanel mainPanel) {
        while (mainPanel.getComponentCount() > 1) {
            mainPanel.remove(1);
        }
    }
}
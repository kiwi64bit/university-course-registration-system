import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

import gui.AdminFrame;
import gui.auth.LoginPanel;
import gui.components.Header;

// Student
import gui.student.StudentDashboard;
import gui.student.AvailableCoursesPanel;
import gui.student.MyRegisteredCoursesPanel;
import gui.student.MySchedulePanel;
import gui.student.MyProfilePanel;

// Lecturer
import gui.lecturer.LecturerDashboard;
import gui.lecturer.MyCoursesPanel;
import gui.lecturer.MySectionsPanel;
import gui.lecturer.EnrolledStudentsPanel;
import repository.CsvTable;
import service.AdminService;
import service.AuthService;
import service.ReportingService;
import service.exception.AuthenticationException;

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
                } catch (AuthenticationException e) {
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
                    case LECTURER -> createLecturerWorkspace(username, mainLayout, mainPanel);
                    case STUDENT -> createStudentWorkspace(username, mainLayout, mainPanel);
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

    private static JPanel createStudentWorkspace(String username, CardLayout mainLayout, JPanel mainPanel) {
        String[] pages = {"Dashboard", "Available Courses", "My Registered Courses", "My Schedule", "My Profile"};
        JPanel[] panels = {
                new StudentDashboard(),
                new AvailableCoursesPanel(),
                new MyRegisteredCoursesPanel(),
                new MySchedulePanel(),
                new MyProfilePanel()
        };
        return createOtherWorkspace(username, "Student", pages, panels, mainLayout, mainPanel);
    }

    private static JPanel createLecturerWorkspace(String username, CardLayout mainLayout, JPanel mainPanel) {
        String[] pages = {"Dashboard", "My Courses", "My Sections", "Enrolled Students"};
        JPanel[] panels = {
                new LecturerDashboard(), new MyCoursesPanel(), new MySectionsPanel(), new EnrolledStudentsPanel()
        };
        return createOtherWorkspace(username, "Lecturer", pages, panels, mainLayout, mainPanel);
    }

    private static JPanel createOtherWorkspace(
            String username,
            String role,
            String[] pages,
            JPanel[] panels,
            CardLayout mainLayout,
            JPanel mainPanel
    ) {
        JPanel workspace = new JPanel(new BorderLayout());
        Header header = new Header();
        header.setUserInfo(username, role);

        CardLayout cardLayout = new CardLayout();
        JPanel content = new JPanel(cardLayout);

        for (int i = 0; i < pages.length; i++) {
            content.add(panels[i], pages[i]);
        }

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setBackground(new Color(23, 37, 84));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("UNIVERSITY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));
        sidebar.add(title);

        for (String page : pages) {
            JButton button = new JButton(page);
            button.setMaximumSize(new Dimension(230, 50));
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(23, 37, 84));
            button.setFont(new Font("Arial", Font.PLAIN, 14));
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.addActionListener(e -> {
                cardLayout.show(content, page);
                header.setPageTitle(page);
            });
            sidebar.add(button);
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(230, 50));
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(23, 37, 84));
        logout.setFont(new Font("Arial", Font.BOLD, 16));
        logout.setBorderPainted(false);
        logout.setFocusPainted(false);
        logout.addActionListener(e -> mainLayout.show(mainPanel, LOGIN_CARD));
        sidebar.add(logout);

        workspace.add(sidebar, BorderLayout.WEST);
        workspace.add(header, BorderLayout.NORTH);
        workspace.add(content, BorderLayout.CENTER);

        return workspace;
    }
}
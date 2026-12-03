package main;

import javax.swing.*;
import java.awt.*;

import gui.auth.LoginPanel;
import gui.components.Sidebar;
import gui.components.Header;

// Admin
import gui.admin.DashboardPanel;
import gui.admin.StudentsPanel;
import gui.admin.LecturersPanel;
import gui.admin.CoursesPanel;
import gui.admin.SectionsPanel;
import gui.admin.ReportsPanel;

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

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("University Course Registration System");

            frame.setSize(1200, 750);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            CardLayout mainLayout = new CardLayout();
            JPanel mainPanel = new JPanel(mainLayout);

            // Login Screen
            LoginPanel loginPanel = new LoginPanel();

            mainPanel.add(loginPanel, "Login");

            // Login Action
            loginPanel.setLoginListener((username, role) -> {

                JPanel workspace;

                if (role.equals("Admin")) {

                    workspace = createAdminWorkspace(username, mainLayout, mainPanel);

                } else if (role.equals("Student")) {

                    workspace = createStudentWorkspace(username, mainLayout, mainPanel);

                } else {

                    workspace = createLecturerWorkspace(username, mainLayout, mainPanel);
                }

                // Remove old workspace
                if (mainPanel.getComponentCount() > 1) {
                    mainPanel.remove(1);
                }

                mainPanel.add(workspace, "Workspace");

                mainLayout.show(mainPanel, "Workspace");

                mainPanel.revalidate();
                mainPanel.repaint();
            });

            frame.add(mainPanel);

            frame.setVisible(true);
        });
    }

    // Admin Workspace
    private static JPanel createAdminWorkspace(
            String username,
            CardLayout mainLayout,
            JPanel mainPanel) {

        JPanel workspace = new JPanel(new BorderLayout());

        Sidebar sidebar = new Sidebar();
        Header header = new Header();

        header.setUserInfo(username, "Administrator");

        CardLayout cardLayout = new CardLayout();
        JPanel content = new JPanel(cardLayout);

        String[] pages = {
                "Dashboard",
                "Students",
                "Lecturers",
                "Courses",
                "Sections",
                "Reports"
        };

        content.add(new DashboardPanel(), "Dashboard");
        content.add(new StudentsPanel(), "Students");
        content.add(new LecturersPanel(), "Lecturers");
        content.add(new CoursesPanel(), "Courses");
        content.add(new SectionsPanel(), "Sections");
        content.add(new ReportsPanel(), "Reports");

        sidebar.setNavigationListener(page -> {

            cardLayout.show(content, page);
            header.setPageTitle(page);
        });

        sidebar.setLogoutListener(() -> {

            mainLayout.show(mainPanel, "Login");
        });

        workspace.add(sidebar, BorderLayout.WEST);
        workspace.add(header, BorderLayout.NORTH);
        workspace.add(content, BorderLayout.CENTER);

        return workspace;
    }

    // Student Workspace
    private static JPanel createStudentWorkspace(
            String username,
            CardLayout mainLayout,
            JPanel mainPanel) {

        String[] pages = {
                "Dashboard",
                "Available Courses",
                "My Registered Courses",
                "My Schedule",
                "My Profile"
        };

        JPanel[] panels = {
                new StudentDashboard(),
                new AvailableCoursesPanel(),
                new MyRegisteredCoursesPanel(),
                new MySchedulePanel(),
                new MyProfilePanel()
        };

        return createOtherWorkspace(
                username, "Student", pages, panels, mainLayout, mainPanel
        );
    }

    // Lecturer Workspace
    private static JPanel createLecturerWorkspace(
            String username,
            CardLayout mainLayout,
            JPanel mainPanel) {

        String[] pages = {
                "Dashboard",
                "My Courses",
                "My Sections",
                "Enrolled Students"
        };

        JPanel[] panels = {
                new LecturerDashboard(),
                new MyCoursesPanel(),
                new MySectionsPanel(),
                new EnrolledStudentsPanel()
        };

        return createOtherWorkspace(
                username, "Lecturer", pages, panels, mainLayout, mainPanel
        );
    }

    // Student and Lecturer Navigation
    private static JPanel createOtherWorkspace(
            String username,
            String role,
            String[] pages,
            JPanel[] panels,
            CardLayout mainLayout,
            JPanel mainPanel) {

        JPanel workspace = new JPanel(new BorderLayout());

        Header header = new Header();
        header.setUserInfo(username, role);

        CardLayout cardLayout = new CardLayout();
        JPanel content = new JPanel(cardLayout);

        for (int i = 0; i < pages.length; i++) {

            content.add(panels[i], pages[i]);
        }

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setBackground(new Color(23, 37, 84));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("UNIVERSITY");

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setBorder(
                BorderFactory.createEmptyBorder(30, 10, 30, 10)
        );

        sidebar.add(title);

        // Navigation Buttons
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

        // Logout Button
        JButton logout = new JButton("Logout");

        logout.setMaximumSize(new Dimension(230, 50));
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(23, 37, 84));
        logout.setFont(new Font("Arial", Font.BOLD, 16));

        logout.setBorderPainted(false);
        logout.setFocusPainted(false);

        logout.addActionListener(e -> {

            mainLayout.show(mainPanel, "Login");
        });

        sidebar.add(logout);

        workspace.add(sidebar, BorderLayout.WEST);
        workspace.add(header, BorderLayout.NORTH);
        workspace.add(content, BorderLayout.CENTER);

        return workspace;
    }
}
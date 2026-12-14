package gui;

import gui.components.Header;
import gui.components.Sidebar;
import gui.student.AvailableCoursesPanel;
import gui.student.MyProfilePanel;
import gui.student.MyRegisteredCoursesPanel;
import gui.student.MySchedulePanel;
import gui.student.StudentDashboard;
import service.AuthService;
import service.RegistrationService;

import javax.swing.*;
import java.awt.*;

public class StudentFrame extends JPanel {
    private final Header header;
    private final Sidebar sidebar;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;
    private final AuthService authService;
    private final RegistrationService registrationService;
    private final StudentDashboard dashboardPanel;
    private final AvailableCoursesPanel availableCoursesPanel;
    private final MyRegisteredCoursesPanel registeredCoursesPanel;
    private final MySchedulePanel schedulePanel;
    private final MyProfilePanel profilePanel;
    private String firstPageName;

    public StudentFrame(AuthService authService, RegistrationService registrationService, Runnable onLogout) {
        super(new BorderLayout());
        this.authService = authService;
        this.registrationService = registrationService;

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        header = new Header();
        sidebar = new Sidebar("University");

        dashboardPanel = new StudentDashboard();
        availableCoursesPanel = new AvailableCoursesPanel();
        registeredCoursesPanel = new MyRegisteredCoursesPanel();
        schedulePanel = new MySchedulePanel();
        profilePanel = new MyProfilePanel();

        refreshUserInfo(authService);
        header.setPageTitle("Dashboard");

        sidebar.setNavigationListener(this::navigateTo);
        sidebar.setLogoutListener(() -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        add(sidebar, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        initDefaultPages();
    }

    private void initDefaultPages() {
        addPage("Dashboard", dashboardPanel);
        addPage("Available Courses", availableCoursesPanel);
        addPage("My Registered Courses", registeredCoursesPanel);
        addPage("My Schedule", schedulePanel);
        addPage("My Profile", profilePanel);
    }

    public void addPage(String name, JPanel page) {
        sidebar.addLink(name);
        contentPanel.add(page, name);

        if (firstPageName == null) {
            firstPageName = name;
            contentLayout.show(contentPanel, name);
            header.setPageTitle(name);
        }

        sidebar.revalidate();
        sidebar.repaint();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void navigateTo(String page) {
        if (page == null || page.isBlank()) {
            return;
        }
        contentLayout.show(contentPanel, page);
        header.setPageTitle(page);
    }

    public void refreshUserInfo(AuthService authService) {
        if (authService != null && authService.getCurrentUser() != null) {
            var user = authService.getCurrentUser();
            header.setUserInfo(user.fullName(), user.role().toString());
        } else {
            header.setUserInfo("Guest", "Student");
        }
    }

    private String resolveDisplayName(String fullName, String username) {
        if (fullName != null && !fullName.isBlank()) {
            return fullName.trim();
        }
        return (username == null || username.isBlank()) ? "Student" : username.trim();
    }
}
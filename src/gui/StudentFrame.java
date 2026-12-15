package gui;

import gui.components.Header;
import gui.components.Sidebar;
import gui.student.*;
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
    private final AvailableSectionsPanel availableSectionsPanel;
    private final MyRegisteredCoursesPanel registeredCoursesPanel;
    private final MyRegisteredSectionsPanel registeredSectionsPanel;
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

        dashboardPanel = new StudentDashboard(authService.getCurrentUser().fullName());
        dashboardPanel.setActionListener(this::navigateTo);

        availableCoursesPanel = new AvailableCoursesPanel(authService, registrationService, this::refreshStudentViews);
        availableSectionsPanel = new AvailableSectionsPanel(
                authService,
                registrationService,
                this::refreshStudentViews
        );

        registeredCoursesPanel = new MyRegisteredCoursesPanel(
                authService,
                registrationService,
                this::refreshStudentViews
        );
        registeredSectionsPanel = new MyRegisteredSectionsPanel(
                authService,
                registrationService,
                this::refreshStudentViews
        );
        schedulePanel = new MySchedulePanel(authService, registrationService);
        profilePanel = new MyProfilePanel(authService, this::refreshStudentViews);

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
        refreshDashboardStats();
    }

    private void initDefaultPages() {
        addPage("Dashboard", dashboardPanel);
        addPage("Available Courses", availableCoursesPanel);
        addPage("Available Sections", availableSectionsPanel);
        addPage("My Registered Courses", registeredCoursesPanel);
        addPage("My Registered Sections", registeredSectionsPanel);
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

        if ("Dashboard".equals(page)) {
            refreshDashboardStats();
        }
    }

    public void refreshDashboardStats() {
        dashboardPanel.refreshStats(authService.getCurrentUser().id(), registrationService);
    }

    public void refreshUserInfo(AuthService authService) {
        if (authService != null && authService.getCurrentUser() != null) {
            var user = authService.getCurrentUser();
            header.setUserInfo(user.fullName(), user.role().toString());
            dashboardPanel.setStudentName(user.fullName());
        } else {
            header.setUserInfo("Guest", "Student");
            dashboardPanel.setStudentName("Student");
        }
    }

    public void refreshStudentViews() {
        refreshDashboardStats();
        availableCoursesPanel.refreshData();
        availableSectionsPanel.refreshData();
        registeredCoursesPanel.refreshData();
        registeredSectionsPanel.refreshData();
        schedulePanel.refreshData();
        profilePanel.refreshProfile();
    }
}
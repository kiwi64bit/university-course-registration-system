package gui;

import gui.components.Header;
import gui.components.Sidebar;
import gui.lecturer.EnrolledStudentsPanel;
import gui.lecturer.LecturerDashboard;
import gui.lecturer.MyCoursesPanel;
import gui.lecturer.MySectionsPanel;
import service.AuthService;
import service.RegistrationService;
import service.ReportingService;

import javax.swing.*;
import java.awt.*;

public class LecturerFrame extends JPanel {
    private final Header header;
    private final Sidebar sidebar;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;
    private final AuthService authService;
    private final RegistrationService registrationService;
    private final ReportingService reportingService;
    private final LecturerDashboard dashboardPanel;
    private final MyCoursesPanel myCoursesPanel;
    private final MySectionsPanel mySectionsPanel;
    private final EnrolledStudentsPanel enrolledStudentsPanel;
    private String firstPageName;

    public LecturerFrame(
            AuthService authService,
            RegistrationService registrationService,
            ReportingService reportingService,
            Runnable onLogout
    ) {
        super(new BorderLayout());
        this.authService = authService;
        this.registrationService = registrationService;
        this.reportingService = reportingService;

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        header = new Header();
        sidebar = new Sidebar("University");

        dashboardPanel = new LecturerDashboard((
                authService.getCurrentUser() != null ? authService.getCurrentUser().fullName() : "Lecturer"
        ));
        dashboardPanel.setActionListener(this::navigateTo);

        myCoursesPanel = new MyCoursesPanel(authService, registrationService);
        mySectionsPanel = new MySectionsPanel(authService, registrationService);
        enrolledStudentsPanel = new EnrolledStudentsPanel(authService, registrationService, reportingService);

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
        addPage("My Courses", myCoursesPanel);
        addPage("My Sections", mySectionsPanel);
        addPage("Enrolled Students", enrolledStudentsPanel);
    }

    public void refreshDashboardStats() {
        dashboardPanel.refreshStats(authService.getCurrentUser().id(), registrationService, reportingService);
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
        refreshLecturerViews();
    }

    public void refreshUserInfo(AuthService authService) {
        if (authService != null && authService.getCurrentUser() != null) {
            var user = authService.getCurrentUser();
            header.setUserInfo(user.fullName(), user.role().toString());
            dashboardPanel.setLecturerName(user.fullName());
        } else {
            header.setUserInfo("Guest", "Lecturer");
            dashboardPanel.setLecturerName("Lecturer");
        }
    }

    public void refreshLecturerViews() {
        refreshDashboardStats();
        myCoursesPanel.refreshData();
        mySectionsPanel.refreshData();
    }
}
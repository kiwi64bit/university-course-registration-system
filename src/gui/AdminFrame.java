package gui;

import gui.admin.*;
import gui.components.Header;
import gui.components.Sidebar;
import service.AdminService;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JPanel {
    private final Header header;
    private final Sidebar sidebar;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;
    private final AdminService adminService;
    private final DashboardPanel dashboardPanel;
    private String firstPageName;

    public AdminFrame(AuthService authService, AdminService adminService, Runnable onLogout) {
        super(new BorderLayout());
        this.adminService = adminService;

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        header = new Header();
        sidebar = new Sidebar("University");

        String currentUsername = (authService != null && authService.getCurrentUser() != null)
                ? authService.getCurrentUser().username()
                : "Admin";

        dashboardPanel = new DashboardPanel(currentUsername);
        dashboardPanel.setActionListener(this::navigateTo);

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
        addPage("Students", new StudentsPanel(adminService, this::refreshDashboardStats));
        addPage("Lecturers", new LecturersPanel(adminService, this::refreshDashboardStats));
        addPage("Courses", new CoursesPanel(adminService, this::refreshDashboardStats));
        addPage("Sections", new SectionsPanel(adminService, this::refreshDashboardStats));
        addPage("Reports", new ReportsPanel());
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
        if (adminService != null) {
            dashboardPanel.refreshStats(adminService);
        }
    }

    public void refreshUserInfo(AuthService authService) {
        if (authService != null && authService.getCurrentUser() != null) {
            var user = authService.getCurrentUser();
            header.setUserInfo(user.fullName().trim(), user.role().name());
            dashboardPanel.setUserName(user.fullName().trim());
        } else {
            header.setUserInfo("Guest", "Administrator");
            dashboardPanel.setUserName("Admin");
        }
    }
}
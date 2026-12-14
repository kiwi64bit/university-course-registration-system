package gui;

import gui.admin.*;
import gui.components.Header;
import gui.components.Sidebar;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class AdminPanel extends JPanel {
    private final Header header;
    private final Sidebar sidebar;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;
    private String firstPageName;

    public AdminPanel(AuthService authService, Runnable onLogout) {
        super(new BorderLayout());
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        header = new Header();
        refreshUserInfo(authService);
        header.setPageTitle("Dashboard");

        sidebar = new Sidebar("University");
        sidebar.setNavigationListener(page -> {
            contentLayout.show(contentPanel, page);
            header.setPageTitle(page);
        });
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
        addPage("Dashboard", new DashboardPanel());
        addPage("Students", new StudentsPanel());
        addPage("Lecturers", new LecturersPanel());
        addPage("Courses", new CoursesPanel());
        addPage("Sections", new SectionsPanel());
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

    public void refreshUserInfo(AuthService authService) {
        if (authService != null && authService.getCurrentUser() != null) {
            var user = authService.getCurrentUser();
            header.setUserInfo(user.username(), user.role().toString());
        } else {
            header.setUserInfo("Guest", "Administrator");
        }
    }
}
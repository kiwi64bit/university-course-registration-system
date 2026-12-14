package gui.admin;

import service.AdminService;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {

    private static final String STUDENTS_KEY = "Total Students";
    private static final String LECTURERS_KEY = "Total Lecturers";
    private static final String COURSES_KEY = "Total Courses";
    private static final String SECTIONS_KEY = "Total Sections";

    private final JLabel welcomeLabel;
    private final Map<String, JLabel> statLabels = new HashMap<>();
    private Consumer<String> actionListener;

    public DashboardPanel() {
        this("Admin");
    }

    public DashboardPanel(String username) {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        welcomeLabel = new JLabel();
        setUsername(username);

        add(createWelcomePanel(), BorderLayout.NORTH);
        add(createCardsPanel(), BorderLayout.CENTER);
        add(createActionsPanel(), BorderLayout.SOUTH);
    }

    private JPanel createWelcomePanel() {
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setBackground(new Color(245, 247, 250));

        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(30, 41, 59));
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Here's what's happening in your university today.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomePanel.add(welcomeLabel);
        welcomePanel.add(Box.createVerticalStrut(10));
        welcomePanel.add(subtitle);
        return welcomePanel;
    }

    private JPanel createCardsPanel() {
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 20));
        cardsPanel.setBackground(new Color(245, 247, 250));

        cardsPanel.add(createCard(STUDENTS_KEY, "—"));
        cardsPanel.add(createCard(LECTURERS_KEY, "—"));
        cardsPanel.add(createCard(COURSES_KEY, "—"));
        cardsPanel.add(createCard(SECTIONS_KEY, "—"));
        return cardsPanel;
    }

    private JPanel createActionsPanel() {
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        actionsPanel.setBackground(new Color(245, 247, 250));

        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(new Font("Arial", Font.BOLD, 20));
        actionsPanel.add(actionsTitle);

        String[][] actions = {
                {"Manage Students", "Students"},
                {"Manage Courses", "Courses"},
                {"Manage Lecturers", "Lecturers"},
                {"Manage Sections", "Sections"}
        };

        for (String[] action : actions) {
            String label = action[0];
            String targetPage = action[1];

            JButton button = new JButton(label);
            button.setBackground(new Color(8, 45, 115));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.addActionListener(e -> {
                if (actionListener != null) {
                    actionListener.accept(targetPage);
                }
            });
            actionsPanel.add(button);
        }
        return actionsPanel;
    }

    private JPanel createCard(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 30));
        valueLabel.setForeground(new Color(8, 45, 115));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        statLabels.put(title, valueLabel);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(valueLabel);
        return card;
    }

    public void setUsername(String username) {
        String safeName = (username == null || username.isBlank()) ? "Admin" : username.trim();
        welcomeLabel.setText("Welcome Back, " + safeName + "!");
    }

    public void setStats(int students, int lecturers, int courses, int sections) {
        statLabels.get(STUDENTS_KEY).setText(String.valueOf(students));
        statLabels.get(LECTURERS_KEY).setText(String.valueOf(lecturers));
        statLabels.get(COURSES_KEY).setText(String.valueOf(courses));
        statLabels.get(SECTIONS_KEY).setText(String.valueOf(sections));
    }

    public void refreshStats(AdminService adminService) {
        if (adminService == null) {
            return;
        }
        int students = (int) adminService.listUsers().stream()
                .filter(u -> "STUDENT".equalsIgnoreCase(u.role().name()))
                .count();
        int lecturers = (int) adminService.listUsers().stream()
                .filter(u -> "LECTURER".equalsIgnoreCase(u.role().name()))
                .count();
        int courses = adminService.listCourses().size();
        int sections = adminService.listSections().size();
        setStats(students, lecturers, courses, sections);
    }

    public void setActionListener(Consumer<String> actionListener) {
        this.actionListener = actionListener;
    }
}
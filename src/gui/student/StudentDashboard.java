package gui.student;

import service.RegistrationService;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class StudentDashboard extends JPanel {

    private static final String AVAILABLE_COURSES_KEY = "Available Courses";
    private static final String REGISTERED_COURSES_KEY = "Registered Courses";
    private static final String REGISTERED_SECTIONS_KEY = "Registered Sections";
    private static final String TOTAL_CREDITS_KEY = "Total Credits";

    private final JLabel welcomeLabel;
    private final Map<String, JLabel> statLabels = new HashMap<>();
    private Consumer<String> actionListener;

    public StudentDashboard() {
        this("Student");
    }

    public StudentDashboard(String studentName) {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        welcomeLabel = new JLabel();
        setStudentName(studentName);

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

        JLabel subtitle = new JLabel("Track your courses, sections, and weekly schedule.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomePanel.add(welcomeLabel);
        welcomePanel.add(Box.createVerticalStrut(10));
        welcomePanel.add(subtitle);
        return welcomePanel;
    }

    private JPanel createCardsPanel() {
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setBackground(new Color(245, 247, 250));

        cardsPanel.add(createCard(AVAILABLE_COURSES_KEY, "—"));
        cardsPanel.add(createCard(REGISTERED_COURSES_KEY, "—"));
        cardsPanel.add(createCard(REGISTERED_SECTIONS_KEY, "—"));
        cardsPanel.add(createCard(TOTAL_CREDITS_KEY, "—"));
        return cardsPanel;
    }

    private JPanel createActionsPanel() {
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        actionsPanel.setBackground(new Color(245, 247, 250));

        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(new Font("Arial", Font.BOLD, 20));
        actionsPanel.add(actionsTitle);

        String[] pages = {
                "Available Courses",
                "My Registered Courses",
                "My Schedule",
                "My Profile"
        };

        for (String page : pages) {
            JButton button = new JButton(page);
            button.setBackground(new Color(8, 45, 115));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.addActionListener(e -> {
                if (actionListener != null) {
                    actionListener.accept(page);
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

    public void setStudentName(String studentName) {
        String safeName = (studentName == null || studentName.isBlank()) ? "Student" : studentName.trim();
        welcomeLabel.setText("Welcome Back, " + safeName + "!");
    }

    public void setStats(int availableCourses, int registeredCourses, int registeredSections, int totalCredits) {
        statLabels.get(AVAILABLE_COURSES_KEY).setText(String.valueOf(availableCourses));
        statLabels.get(REGISTERED_COURSES_KEY).setText(String.valueOf(registeredCourses));
        statLabels.get(REGISTERED_SECTIONS_KEY).setText(String.valueOf(registeredSections));
        statLabels.get(TOTAL_CREDITS_KEY).setText(String.valueOf(totalCredits));
    }

    public void refreshStats(String studentId, RegistrationService registrationService) {
        int availableCourses = registrationService.listAvailableCourses().size();
        int registeredCourses = registrationService.listRegisteredCourses(studentId).size();
        int registeredSections = registrationService.listRegisteredSections(studentId).size();
        int totalCredits = registrationService.getTotalRegisteredCredits(studentId);
        setStats(availableCourses, registeredCourses, registeredSections, totalCredits);
    }

    public void setActionListener(Consumer<String> actionListener) {
        this.actionListener = actionListener;
    }
}
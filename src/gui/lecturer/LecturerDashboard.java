package gui.lecturer;

import model.Course;
import model.Section;
import service.RegistrationService;
import service.ReportingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class LecturerDashboard extends JPanel {

    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);

    private final JLabel welcomeLabel;
    private final JLabel coursesValueLabel;
    private final JLabel sectionsValueLabel;
    private final JLabel studentsValueLabel;
    private final DefaultTableModel summaryModel;
    private final JTable summaryTable;

    private Consumer<String> actionListener;
    private String currentLecturerId;
    private RegistrationService registrationService;
    private ReportingService reportingService;

    public LecturerDashboard(String lecturerName) {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        titleGroup.setOpaque(false);

        JLabel titleLabel = new JLabel("Lecturer Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);

        welcomeLabel = new JLabel("Welcome, " +
                                  (lecturerName == null || lecturerName.isBlank() ? "Lecturer" : lecturerName));
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomeLabel.setForeground(TEXT_MUTED);

        titleGroup.add(titleLabel);
        titleGroup.add(welcomeLabel);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(ACCENT_BLUE);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setPreferredSize(new Dimension(110, 38));
        refreshButton.addActionListener(_ -> refreshStats(currentLecturerId, registrationService, reportingService));

        headerPanel.add(titleGroup, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);

        // KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        kpiGrid.setOpaque(false);

        coursesValueLabel = new JLabel("0");
        sectionsValueLabel = new JLabel("0");
        studentsValueLabel = new JLabel("0");

        kpiGrid.add(createKpiCard("Assigned Courses", coursesValueLabel, ACCENT_BLUE));
        kpiGrid.add(createKpiCard("My Sections", sectionsValueLabel, new Color(15, 118, 110)));
        kpiGrid.add(createKpiCard("Enrolled Students", studentsValueLabel, new Color(79, 70, 229)));

        // Quick Actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.add(createNavButton("My Courses"));
        actionsPanel.add(createNavButton("My Sections"));
        actionsPanel.add(createNavButton("Enrolled Students"));

        JPanel topSection = new JPanel(new BorderLayout(0, 18));
        topSection.setOpaque(false);
        topSection.add(headerPanel, BorderLayout.NORTH);
        topSection.add(kpiGrid, BorderLayout.CENTER);
        topSection.add(actionsPanel, BorderLayout.SOUTH);
        add(topSection, BorderLayout.NORTH);

        // Summary Table
        String[] columns = {"Section ID", "Course Code", "Course Title", "Schedule", "Capacity"};
        summaryModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        summaryTable = new JTable(summaryModel);
        summaryTable.setRowHeight(36);
        summaryTable.setFont(new Font("Arial", Font.PLAIN, 13));
        summaryTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        summaryTable.getTableHeader().setBackground(new Color(226, 232, 240));
        summaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(summaryTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Sections Overview"));
        scrollPane.setBackground(CARD_BG);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setActionListener(Consumer<String> actionListener) {
        this.actionListener = actionListener;
    }

    public void setLecturerName(String name) {
        String display = (name == null || name.isBlank()) ? "Lecturer" : name;
        welcomeLabel.setText("Welcome, " + display);
    }

    public void refreshStats(
            String lecturerId,
            RegistrationService registrationService,
            ReportingService reportingService
    ) {
        this.currentLecturerId = lecturerId;
        this.registrationService = registrationService;
        this.reportingService = reportingService;

        summaryModel.setRowCount(0);

        Map<String, Course> courseByCode = new HashMap<>();
        int assignedCourses = 0;
        for (Course course : registrationService.listAvailableCourses()) {
            courseByCode.put(course.code(), course);
            if (lecturerId.equals(course.lecturerId())) {
                assignedCourses++;
            }
        }

        List<Section> sections = registrationService.listAvailableSections();
        int mySections = 0;
        for (Section section : sections) {
            if (!lecturerId.equals(section.lecturerId())) {
                continue;
            }
            mySections++;
            Course course = courseByCode.get(section.courseCode());
            String title = course != null ? course.title() : "";
            String schedule = section.timeSlot() != null ? section.timeSlot().toString() : "";
            summaryModel.addRow(new Object[]{
                    section.id(), section.courseCode(), title, schedule, section.capacity()
            });
        }

        int enrolledStudentsTotal = 0;
        for (ReportingService.SectionCapacityRow row : reportingService.getSectionCapacityReport()) {
            if (lecturerId.equals(row.lecturerId())) {
                enrolledStudentsTotal += row.registeredStudents();
            }
        }

        coursesValueLabel.setText(String.valueOf(assignedCourses));
        sectionsValueLabel.setText(String.valueOf(mySections));
        studentsValueLabel.setText(String.valueOf(enrolledStudentsTotal));
    }

    private JPanel createKpiCard(String labelText, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel title = new JLabel(labelText);
        title.setFont(new Font("Arial", Font.PLAIN, 13));
        title.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(TEXT_DARK);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton createNavButton(String targetPage) {
        JButton button = new JButton(targetPage);
        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_DARK);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(9, 16, 9, 16)
        ));
        button.addActionListener(_ -> {
            if (actionListener != null) {
                actionListener.accept(targetPage);
            }
        });
        return button;
    }
}
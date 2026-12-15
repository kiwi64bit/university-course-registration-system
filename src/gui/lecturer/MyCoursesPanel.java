package gui.lecturer;

import model.Course;
import model.Section;
import service.AuthService;
import service.RegistrationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class MyCoursesPanel extends JPanel {

    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);

    private final AuthService authService;
    private final RegistrationService registrationService;

    private final DefaultTableModel tableModel;
    private final JTable coursesTable;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final JLabel countLabel;

    public MyCoursesPanel(AuthService authService, RegistrationService registrationService) {
        this.authService = authService;
        this.registrationService = registrationService;

        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {
                "Course Code", "Course Title", "Credit Hours", "Sections Count", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        coursesTable = new JTable(tableModel);
        coursesTable.setRowHeight(40);
        coursesTable.setFont(new Font("Arial", Font.PLAIN, 13));
        coursesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        coursesTable.getTableHeader().setBackground(new Color(226, 232, 240));
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        coursesTable.setRowSorter(sorter);

        searchField = new JTextField();
        countLabel = new JLabel("0 courses");
        countLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        countLabel.setForeground(TEXT_MUTED);

        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(coursesTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("My Courses");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT_DARK);

        titleGroup.add(title);
        titleGroup.add(countLabel);
        headerPanel.add(titleGroup, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(260, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Search Assigned Courses"));
        searchField.addActionListener(_ -> applySearch());

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        styleButton(searchButton, TEXT_MUTED);
        styleButton(refreshButton, ACCENT_BLUE);

        searchButton.addActionListener(_ -> applySearch());
        refreshButton.addActionListener(_ -> refreshData());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(BG_COLOR);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout(15, 20));
        topPanel.setBackground(BG_COLOR);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        return topPanel;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        if (registrationService == null) {
            countLabel.setText("0 courses");
            return;
        }

        String lecturerId = getCurrentLecturerId();
        if (lecturerId == null || lecturerId.isBlank()) {
            countLabel.setText("0 courses");
            return;
        }

        Map<String, Integer> sectionCountsByCourse = new HashMap<>();
        List<Section> sections = registrationService.listAvailableSections();
        for (Section section : sections) {
            if (lecturerId.equals(section.lecturerId())) {
                sectionCountsByCourse.merge(section.courseCode(), 1, Integer::sum);
            }
        }

        int assignedCount = 0;
        List<Course> courses = registrationService.listAvailableCourses();
        for (Course course : courses) {
            if (!lecturerId.equals(course.lecturerId())) {
                continue;
            }
            assignedCount++;
            int sectionCount = sectionCountsByCourse.getOrDefault(course.code(), 0);
            tableModel.addRow(new Object[]{
                    course.code(), course.title(), course.creditHours(), sectionCount, "Assigned"
            });
        }

        countLabel.setText(assignedCount == 1 ? "1 course" : assignedCount + " courses");
        applySearch();
        coursesTable.repaint();
    }

    private String getCurrentLecturerId() {
        if (authService == null || authService.getCurrentUser() == null) {
            return null;
        }
        return authService.getCurrentUser().id();
    }

    private void applySearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 40));
    }
}
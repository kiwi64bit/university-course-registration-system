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

public class MySectionsPanel extends JPanel {

    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);

    private final AuthService authService;
    private final RegistrationService registrationService;

    private final DefaultTableModel tableModel;
    private final JTable sectionsTable;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final JLabel countLabel;

    public MySectionsPanel(AuthService authService, RegistrationService registrationService) {
        this.authService = authService;
        this.registrationService = registrationService;

        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {
                "Section ID", "Course Code", "Course Title", "Schedule", "Capacity", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sectionsTable = new JTable(tableModel);
        sectionsTable.setRowHeight(40);
        sectionsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        sectionsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        sectionsTable.getTableHeader().setBackground(new Color(226, 232, 240));
        sectionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        sectionsTable.setRowSorter(sorter);

        searchField = new JTextField();
        countLabel = new JLabel("0 sections");
        countLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        countLabel.setForeground(TEXT_MUTED);

        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(sectionsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("My Sections");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT_DARK);

        titleGroup.add(title);
        titleGroup.add(countLabel);
        headerPanel.add(titleGroup, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(260, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Search Assigned Sections"));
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
            countLabel.setText("0 sections");
            return;
        }

        String lecturerId = getCurrentLecturerId();
        if (lecturerId == null || lecturerId.isBlank()) {
            countLabel.setText("0 sections");
            return;
        }

        Map<String, Course> courseByCode = new HashMap<>();
        for (Course course : registrationService.listAvailableCourses()) {
            courseByCode.put(course.code(), course);
        }

        int assignedCount = 0;
        List<Section> sections = registrationService.listAvailableSections();
        for (Section section : sections) {
            if (!lecturerId.equals(section.lecturerId())) {
                continue;
            }
            assignedCount++;
            Course course = courseByCode.get(section.courseCode());
            String title = course != null ? course.title() : "";
            String schedule = section.timeSlot() != null ? section.timeSlot().toString() : "";

            tableModel.addRow(new Object[]{
                    section.id(), section.courseCode(), title, schedule, section.capacity(), "Assigned"
            });
        }

        countLabel.setText(assignedCount == 1 ? "1 section" : assignedCount + " sections");
        applySearch();
        sectionsTable.repaint();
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
package gui.student;

import model.Course;
import model.Section;
import service.AuthService;
import service.RegistrationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class MySchedulePanel extends JPanel {

    private static final Color PALE_GREEN = new Color(220, 252, 231);

    private final AuthService authService;
    private final RegistrationService registrationService;

    private final DefaultTableModel tableModel;
    private final JTable scheduleTable;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;

    public MySchedulePanel(AuthService authService, RegistrationService registrationService) {
        this.authService = authService;
        this.registrationService = registrationService;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {
                "Day", "Time Slot", "Section ID", "Course Code", "Course Title", "Lecturer ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        scheduleTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    comp.setBackground(PALE_GREEN);
                }
                return comp;
            }
        };

        scheduleTable.setRowHeight(40);
        scheduleTable.setFont(new Font("Arial", Font.PLAIN, 13));
        scheduleTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        scheduleTable.getTableHeader().setBackground(new Color(226, 232, 240));
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        scheduleTable.setRowSorter(sorter);

        searchField = new JTextField();
        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("My Schedule");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));
        headerPanel.add(title, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(260, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Filter Schedule"));
        searchField.addActionListener(_ -> applySearch());

        JButton searchButton = new JButton("Filter");
        JButton refreshButton = new JButton("Refresh");
        styleButton(searchButton, new Color(100, 116, 139));
        styleButton(refreshButton, new Color(37, 99, 235));

        searchButton.addActionListener(_ -> applySearch());
        refreshButton.addActionListener(_ -> refreshData());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(new Color(245, 247, 250));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel topPanel = new JPanel(new BorderLayout(15, 20));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        return topPanel;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        if (registrationService == null) {
            return;
        }

        String studentId = getCurrentStudentId();
        if (studentId == null || studentId.isBlank()) {
            return;
        }

        Map<String, Course> courseByCode = new HashMap<>();
        for (Course course : registrationService.listAvailableCourses()) {
            courseByCode.put(course.code(), course);
        }

        List<Section> sections = registrationService.listRegisteredSections(studentId);
        for (Section section : sections) {
            Course course = courseByCode.get(section.courseCode());
            String title = course != null ? course.title() : "";
            String rawSlot = section.timeSlot() != null ? section.timeSlot().toString().trim() : "";

            String day = "TBA";
            String timeSlot = rawSlot;
            if (!rawSlot.isEmpty()) {
                String[] parts = rawSlot.split("\\s+", 2);
                day = parts[0];
                timeSlot = parts.length > 1 ? parts[1] : rawSlot;
            }

            tableModel.addRow(new Object[]{
                    day, timeSlot, section.id(), section.courseCode(), title, section.lecturerId()
            });
        }

        applySearch();
        scheduleTable.repaint();
    }

    private String getCurrentStudentId() {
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
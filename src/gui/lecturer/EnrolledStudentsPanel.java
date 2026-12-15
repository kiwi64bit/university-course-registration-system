package gui.lecturer;

import service.AuthService;
import service.RegistrationService;
import service.ReportingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class EnrolledStudentsPanel extends JPanel {

    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);

    private final AuthService authService;
    private final RegistrationService registrationService;
    private final ReportingService reportingService;

    private final DefaultTableModel tableModel;
    private final JTable studentsTable;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final JLabel countLabel;

    public EnrolledStudentsPanel(
            AuthService authService,
            RegistrationService registrationService,
            ReportingService reportingService
    ) {
        this.authService = authService;
        this.registrationService = registrationService;
        this.reportingService = reportingService;

        setLayout(new BorderLayout(20, 20));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {
                "Section ID", "Course Code", "Student ID", "Student Name", "Username"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(tableModel);
        studentsTable.setRowHeight(40);
        studentsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        studentsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        studentsTable.getTableHeader().setBackground(new Color(226, 232, 240));
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        studentsTable.setRowSorter(sorter);

        searchField = new JTextField();
        countLabel = new JLabel("0 students");
        countLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        countLabel.setForeground(TEXT_MUTED);

        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("Enrolled Students");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT_DARK);

        titleGroup.add(title);
        titleGroup.add(countLabel);
        headerPanel.add(titleGroup, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(280, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Search Students or Sections"));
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

        String lecturerId = getCurrentLecturerId();
        if (lecturerId == null || lecturerId.isBlank() || registrationService == null) {
            countLabel.setText("0 students");
            return;
        }

        List<Object[]> rows = loadEnrollmentRows(lecturerId);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }

        int total = rows.size();
        countLabel.setText(total == 1 ? "1 student" : total + " students");
        applySearch();
        studentsTable.repaint();
    }

    private List<Object[]> loadEnrollmentRows(String lecturerId) {
        if (reportingService == null) {
            return Collections.emptyList();
        }

        List<ReportingService.SectionCapacityRow> lecturerSections = new ArrayList<>();
        for (ReportingService.SectionCapacityRow section : reportingService.getSectionCapacityReport()) {
            if (lecturerId.equals(section.lecturerId()) && section.registeredStudents() > 0) {
                lecturerSections.add(section);
            }
        }

        if (lecturerSections.isEmpty()) {
            return Collections.emptyList();
        }

        List<ReportingService.StudentEnrollmentRow> enrolledStudents = new ArrayList<>();
        for (ReportingService.StudentEnrollmentRow student : reportingService.getRegisteredStudentsReport()) {
            if (student.registeredSections() > 0) {
                enrolledStudents.add(student);
            }
        }

        List<Object[]> rows = new ArrayList<>();
        for (ReportingService.SectionCapacityRow section : lecturerSections) {
            for (ReportingService.StudentEnrollmentRow student : enrolledStudents) {
                rows.add(new Object[]{
                        section.sectionId(),
                        section.courseCode(),
                        student.studentId(),
                        student.fullName(),
                        student.username()
                });
            }
        }
        return rows;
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
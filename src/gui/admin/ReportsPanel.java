package gui.admin;

import service.ReportingService;
import service.ReportingService.CourseEnrollmentRow;
import service.ReportingService.SectionCapacityRow;
import service.ReportingService.StudentEnrollmentRow;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ReportsPanel extends JPanel {

    private static final String REPORT_STUDENTS = "Registered Students";
    private static final String REPORT_COURSES = "Course Enrollment";
    private static final String REPORT_SECTIONS = "Section Capacity & Seats";

    private final ReportingService reportingService;

    private final JComboBox<String> reportSelector;
    private final JTextField searchField;
    private final JLabel summaryLabel;
    private final DefaultTableModel tableModel;
    private final JTable reportTable;
    private final TableRowSorter<DefaultTableModel> sorter;

    public ReportsPanel() {
        this(null);
    }

    public ReportsPanel(ReportingService reportingService) {
        this.reportingService = reportingService;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(40);
        reportTable.setFont(new Font("Arial", Font.PLAIN, 13));
        reportTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        reportTable.getTableHeader().setBackground(new Color(226, 232, 240));
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        reportTable.setRowSorter(sorter);

        reportSelector = new JComboBox<>(new String[]{
                REPORT_STUDENTS, REPORT_COURSES, REPORT_SECTIONS
        });
        searchField = new JTextField();
        summaryLabel = new JLabel(" ");

        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        add(createFooterPanel(), BorderLayout.SOUTH);

        refreshReport();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Generate enrollment summaries and inspect per-section seat availability.");
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(245, 247, 250));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);
        headerPanel.add(titlePanel, BorderLayout.WEST);

        reportSelector.setPreferredSize(new Dimension(230, 40));
        reportSelector.setFont(new Font("Arial", Font.PLAIN, 14));
        reportSelector.setBorder(BorderFactory.createTitledBorder("Report Type"));
        reportSelector.addActionListener(e -> refreshReport());

        searchField.setPreferredSize(new Dimension(220, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Filter Results"));
        searchField.addActionListener(e -> applySearch());

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        JButton exportButton = new JButton("Export CSV");

        styleButton(searchButton, new Color(100, 116, 139));
        styleButton(refreshButton, new Color(37, 99, 235));
        styleButton(exportButton, new Color(16, 185, 129));

        searchButton.addActionListener(e -> applySearch());
        refreshButton.addActionListener(e -> refreshReport());
        exportButton.addActionListener(e -> exportCsv());

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setBackground(new Color(245, 247, 250));
        leftControls.add(reportSelector);
        leftControls.add(searchField);
        leftControls.add(searchButton);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        actionsPanel.setBackground(new Color(245, 247, 250));
        actionsPanel.add(refreshButton);
        actionsPanel.add(exportButton);

        JPanel toolbar = new JPanel(new BorderLayout(15, 10));
        toolbar.setBackground(new Color(245, 247, 250));
        toolbar.add(leftControls, BorderLayout.CENTER);
        toolbar.add(actionsPanel, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(15, 20));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.SOUTH);
        return topPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(245, 247, 250));

        summaryLabel.setFont(new Font("Arial", Font.BOLD, 13));
        summaryLabel.setForeground(new Color(30, 41, 59));
        footer.add(summaryLabel, BorderLayout.WEST);
        return footer;
    }

    public void refreshReport() {
        String selected = (String) reportSelector.getSelectedItem();
        if (REPORT_COURSES.equals(selected)) {
            loadCourseEnrollmentReport();
        } else if (REPORT_SECTIONS.equals(selected)) {
            loadSectionCapacityReport();
        } else {
            loadRegisteredStudentsReport();
        }
        applySearch();
    }

    private void loadRegisteredStudentsReport() {
        tableModel.setColumnIdentifiers(new Object[]{
                "Student ID", "Username", "Full Name", "Registered Courses", "Registered Sections"
        });
        tableModel.setRowCount(0);

        if (reportingService == null) {
            summaryLabel.setText("ReportingService is not available.");
            return;
        }

        List<StudentEnrollmentRow> rows = reportingService.getRegisteredStudentsReport();
        int totalCourses = 0;
        int totalSections = 0;

        for (StudentEnrollmentRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.studentId(), row.username(), row.fullName(), row.registeredCourses(), row.registeredSections()
            });
            totalCourses += row.registeredCourses();
            totalSections += row.registeredSections();
        }

        summaryLabel.setText(String.format(
                "Students: %d  |  Total Course Registrations: %d  |  Total Section Registrations: %d",
                rows.size(),
                totalCourses,
                totalSections
        ));
    }

    private void loadCourseEnrollmentReport() {
        tableModel.setColumnIdentifiers(new Object[]{
                "Course Code", "Course Title", "Lecturer ID", "Credit Hours", "Registered Students", "Sections"
        });
        tableModel.setRowCount(0);

        if (reportingService == null) {
            summaryLabel.setText("ReportingService is not available.");
            return;
        }

        List<CourseEnrollmentRow> rows = reportingService.getCourseEnrollmentReport();
        int totalEnrollments = 0;

        for (CourseEnrollmentRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.courseCode(),
                    row.courseTitle(),
                    row.lecturerId(),
                    row.creditHours(),
                    row.registeredStudents(),
                    row.sectionsCount()
            });
            totalEnrollments += row.registeredStudents();
        }

        summaryLabel.setText(String.format(
                "Courses: %d  |  Total Enrolled Students: %d",
                rows.size(),
                totalEnrollments
        ));
    }

    private void loadSectionCapacityReport() {
        tableModel.setColumnIdentifiers(new Object[]{
                "Section ID", "Course Code", "Lecturer ID", "Time Slot", "Capacity", "Registered", "Available Seats"
        });
        tableModel.setRowCount(0);

        if (reportingService == null) {
            summaryLabel.setText("ReportingService is not available.");
            return;
        }

        List<SectionCapacityRow> rows = reportingService.getSectionCapacityReport();
        int totalCapacity = 0;
        int totalRegistered = 0;
        int totalAvailable = 0;

        for (SectionCapacityRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.sectionId(),
                    row.courseCode(),
                    row.lecturerId(),
                    row.timeSlot(),
                    row.capacity(),
                    row.registeredStudents(),
                    row.availableSeats()
            });
            totalCapacity += row.capacity();
            totalRegistered += row.registeredStudents();
            totalAvailable += row.availableSeats();
        }

        summaryLabel.setText(String.format(
                "Sections: %d  |  Registered: %d / %d  |  Available Seats: %d",
                rows.size(),
                totalRegistered,
                totalCapacity,
                totalAvailable
        ));
    }

    private void applySearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }
    }

    private void exportCsv() {
        if (tableModel.getColumnCount() == 0) {
            JOptionPane.showMessageDialog(this, "No report data to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path target = chooser.getSelectedFile().toPath();
        List<String> lines = new ArrayList<>();

        List<String> headers = new ArrayList<>();
        for (int c = 0; c < tableModel.getColumnCount(); c++) {
            headers.add(sanitizeCsv(tableModel.getColumnName(c)));
        }
        lines.add(String.join(",", headers));

        for (int viewRow = 0; viewRow < reportTable.getRowCount(); viewRow++) {
            int modelRow = reportTable.convertRowIndexToModel(viewRow);
            List<String> cells = new ArrayList<>();
            for (int c = 0; c < tableModel.getColumnCount(); c++) {
                Object val = tableModel.getValueAt(modelRow, c);
                cells.add(sanitizeCsv(val == null ? "" : val.toString()));
            }
            lines.add(String.join(",", cells));
        }

        try {
            Files.write(target, lines, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Report exported to " + target.getFileName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Export failed: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String sanitizeCsv(String value) {
        return value.replace(',', ';').replace('\n', ' ').replace('\r', ' ');
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(115, 40));
    }
}
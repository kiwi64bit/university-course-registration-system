package gui.student;

import model.Course;
import service.AuthService;
import service.RegistrationService;
import service.exception.RegistrationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class AvailableCoursesPanel extends JPanel {

    private static final Color PALE_GREEN = new Color(220, 252, 231);
    private static final int ACTION_COL = 5;

    private final AuthService authService;
    private final RegistrationService registrationService;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable coursesTable;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;
    private final Set<String> registeredCourseCodes = new HashSet<>();

    public AvailableCoursesPanel(
            AuthService authService,
            RegistrationService registrationService,
            Runnable onDataChanged
    ) {
        this.authService = authService;
        this.registrationService = registrationService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {
                "Course Code", "Course Title", "Lecturer ID", "Credit Hours", "Status", "Action"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                if (column != ACTION_COL) {
                    return false;
                }
                String label = String.valueOf(getValueAt(row, ACTION_COL));
                return !label.isEmpty();
            }
        };

        coursesTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);
                if (column == ACTION_COL) {
                    return comp;
                }
                int modelRow = convertRowIndexToModel(row);
                String code = String.valueOf(tableModel.getValueAt(modelRow, 0));
                if (!isRowSelected(row)) {
                    comp.setBackground(registeredCourseCodes.contains(code) ? PALE_GREEN : Color.WHITE);
                }
                return comp;
            }
        };

        coursesTable.setRowHeight(40);
        coursesTable.setFont(new Font("Arial", Font.PLAIN, 13));
        coursesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        coursesTable.getTableHeader().setBackground(new Color(226, 232, 240));
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        coursesTable.setRowSorter(sorter);

        new RowActionCell(ACTION_COL, this::handleRowAction).installOn(coursesTable);

        searchField = new JTextField();
        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(coursesTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Available Courses");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));
        headerPanel.add(title, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(260, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Search Courses"));
        searchField.addActionListener(_ -> applySearch());

        JButton searchButton = new JButton("Search");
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
        registeredCourseCodes.clear();
        if (registrationService == null) {
            return;
        }

        String studentId = getCurrentStudentId();
        if (studentId != null && !studentId.isBlank()) {
            for (Course course : registrationService.listRegisteredCourses(studentId)) {
                registeredCourseCodes.add(course.code());
            }
        }

        List<Course> courses = registrationService.listAvailableCourses();
        for (Course course : courses) {
            boolean isRegistered = registeredCourseCodes.contains(course.code());

            tableModel.addRow(new Object[]{
                    course.code(),
                    course.title(),
                    course.lecturerId(),
                    course.creditHours(),
                    isRegistered ? "Registered" : "Available",
                    isRegistered ? "Withdraw" : "Register"
            });
        }

        applySearch();
        coursesTable.repaint();
    }

    private void handleRowAction(int modelRow) {
        if (registrationService == null) {
            return;
        }
        String studentId = getCurrentStudentId();
        if (studentId == null || studentId.isBlank()) {
            JOptionPane.showMessageDialog(this, "No active student session found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String courseCode = String.valueOf(tableModel.getValueAt(modelRow, 0));
        boolean isRegistered = registeredCourseCodes.contains(courseCode);

        try {
            if (isRegistered) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Withdraw from course " + courseCode + "? This will also withdraw its sections.",
                        "Confirm Withdraw",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
                registrationService.withdrawCourse(studentId, courseCode);
                JOptionPane.showMessageDialog(this, "Withdrawn from course " + courseCode + ".");
            } else {
                registrationService.registerCourse(studentId, courseCode);
                JOptionPane.showMessageDialog(this, "Registered for course " + courseCode + ".");
            }

            refreshData();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (RegistrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.WARNING_MESSAGE);
        }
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
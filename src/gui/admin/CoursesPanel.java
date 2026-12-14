package gui.admin;

import model.Course;
import service.AdminService;
import service.exception.AdministrationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

public class CoursesPanel extends JPanel {

    private final AdminService adminService;
    private final Runnable onDataChanged;

    private final JTable coursesTable;
    private final DefaultTableModel tableModel;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;

    public CoursesPanel() {
        this(null, null);
    }

    public CoursesPanel(AdminService adminService, Runnable onDataChanged) {
        this.adminService = adminService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {"Course Code", "Course Title", "Lecturer ID", "Credit Hours"};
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
        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(coursesTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshCourses();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Courses Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Manage university courses, credit hours, and assigned lecturers.");
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(245, 247, 250));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);
        headerPanel.add(titlePanel, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(250, 40));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createTitledBorder("Search Course"));
        searchField.addActionListener(e -> applySearch());

        JButton searchButton = new JButton("Search");
        JButton addButton = new JButton("+ Add Course");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        styleButton(searchButton, new Color(100, 116, 139));
        styleButton(addButton, new Color(37, 99, 235));
        styleButton(updateButton, new Color(16, 185, 129));
        styleButton(deleteButton, new Color(220, 38, 38));

        searchButton.addActionListener(e -> applySearch());
        addButton.addActionListener(e -> showAddDialog());
        updateButton.addActionListener(e -> showUpdateDialog());
        deleteButton.addActionListener(e -> deleteSelectedCourse());

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(new Color(245, 247, 250));
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        actionsPanel.setBackground(new Color(245, 247, 250));
        actionsPanel.add(addButton);
        actionsPanel.add(updateButton);
        actionsPanel.add(deleteButton);

        JPanel toolbar = new JPanel(new BorderLayout(15, 10));
        toolbar.setBackground(new Color(245, 247, 250));
        toolbar.add(searchPanel, BorderLayout.CENTER);
        toolbar.add(actionsPanel, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(15, 20));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.SOUTH);
        return topPanel;
    }

    public void refreshCourses() {
        tableModel.setRowCount(0);
        if (adminService == null) {
            return;
        }
        List<Course> courses = adminService.listCourses();
        for (Course course : courses) {
            tableModel.addRow(new Object[]{
                    course.code(),
                    course.title(),
                    course.lecturerId(),
                    course.creditHours()
            });
        }
    }

    private void applySearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }
    }

    private void showAddDialog() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField lecturerField = new JTextField();
        JTextField hoursField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Course Code:"));
        form.add(codeField);
        form.add(new JLabel("Course Title:"));
        form.add(titleField);
        form.add(new JLabel("Lecturer ID:"));
        form.add(lecturerField);
        form.add(new JLabel("Credit Hours:"));
        form.add(hoursField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Course", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String code = codeField.getText().trim();
        String courseTitle = titleField.getText().trim();
        String lecturerId = lecturerField.getText().trim();
        String hoursText = hoursField.getText().trim();

        Integer creditHours = parseAndValidateCourse(code, courseTitle, lecturerId, hoursText);
        if (creditHours == null) {
            return;
        }

        try {
            Course course = new Course(code, courseTitle, lecturerId, creditHours);
            adminService.addCourse(course);
            refreshCourses();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Course added successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showUpdateDialog() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int viewRow = coursesTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a course first.");
            return;
        }

        int modelRow = coursesTable.convertRowIndexToModel(viewRow);
        String code = String.valueOf(tableModel.getValueAt(modelRow, 0));

        Course existing = adminService.listCourses().stream()
                .filter(c -> c.code().equals(code))
                .findFirst()
                .orElse(null);

        if (existing == null) {
            JOptionPane.showMessageDialog(this, "Course not found.", "Error", JOptionPane.ERROR_MESSAGE);
            refreshCourses();
            return;
        }

        JTextField codeField = new JTextField(existing.code());
        codeField.setEditable(false);
        JTextField titleField = new JTextField(existing.title());
        JTextField lecturerField = new JTextField(existing.lecturerId());
        JTextField hoursField = new JTextField(String.valueOf(existing.creditHours()));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Course Code:"));
        form.add(codeField);
        form.add(new JLabel("Course Title:"));
        form.add(titleField);
        form.add(new JLabel("Lecturer ID:"));
        form.add(lecturerField);
        form.add(new JLabel("Credit Hours:"));
        form.add(hoursField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Course", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String courseTitle = titleField.getText().trim();
        String lecturerId = lecturerField.getText().trim();
        String hoursText = hoursField.getText().trim();

        Integer creditHours = parseAndValidateCourse(code, courseTitle, lecturerId, hoursText);
        if (creditHours == null) {
            return;
        }

        try {
            Course updated = new Course(code, courseTitle, lecturerId, creditHours);
            adminService.updateCourse(updated);
            refreshCourses();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Course updated successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedCourse() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int viewRow = coursesTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a course first.");
            return;
        }

        int modelRow = coursesTable.convertRowIndexToModel(viewRow);
        String code = String.valueOf(tableModel.getValueAt(modelRow, 0));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete course '" + code + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            adminService.deleteCourse(code);
            refreshCourses();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Course deleted successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer parseAndValidateCourse(String code, String courseTitle, String lecturerId, String hoursText) {
        if (code.isEmpty() || courseTitle.isEmpty() || lecturerId.isEmpty() || hoursText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (containsComma(code, courseTitle, lecturerId, hoursText)) {
            JOptionPane.showMessageDialog(this, "Commas are not allowed in CSV fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            int creditHours = Integer.parseInt(hoursText);
            if (creditHours <= 0) {
                JOptionPane.showMessageDialog(this, "Credit hours must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return creditHours;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Credit hours must be a valid integer.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private boolean containsComma(String... values) {
        for (String value : values) {
            if (value.indexOf(',') >= 0) {
                return true;
            }
        }
        return false;
    }

    private void notifyDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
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
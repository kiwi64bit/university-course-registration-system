package gui.admin;

import model.Section;
import model.TimeSlot;
import service.AdminService;
import service.exception.AdministrationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

public class SectionsPanel extends JPanel {

    private final AdminService adminService;
    private final Runnable onDataChanged;

    private final JTable sectionsTable;
    private final DefaultTableModel tableModel;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;

    public SectionsPanel() {
        this(null, null);
    }

    public SectionsPanel(AdminService adminService, Runnable onDataChanged) {
        this.adminService = adminService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {"Section ID", "Course Code", "Lecturer ID", "Time Slot", "Capacity"};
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
        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(sectionsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshSections();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Sections Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Manage course sections, lecturer assignments, schedules, and capacities.");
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
        searchField.setBorder(BorderFactory.createTitledBorder("Search Section"));
        searchField.addActionListener(e -> applySearch());

        JButton searchButton = new JButton("Search");
        JButton addButton = new JButton("+ Add Section");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        styleButton(searchButton, new Color(100, 116, 139));
        styleButton(addButton, new Color(37, 99, 235));
        styleButton(updateButton, new Color(16, 185, 129));
        styleButton(deleteButton, new Color(220, 38, 38));

        searchButton.addActionListener(e -> applySearch());
        addButton.addActionListener(e -> showAddDialog());
        updateButton.addActionListener(e -> showUpdateDialog());
        deleteButton.addActionListener(e -> deleteSelectedSection());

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

    public void refreshSections() {
        tableModel.setRowCount(0);
        if (adminService == null) {
            return;
        }
        List<Section> sections = adminService.listSections();
        for (Section section : sections) {
            tableModel.addRow(new Object[]{
                    section.id(),
                    section.courseCode(),
                    section.lecturerId(),
                    formatTimeSlot(section.timeSlot()),
                    section.capacity()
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

        JTextField idField = new JTextField();
        JTextField courseCodeField = new JTextField();
        JTextField lecturerIdField = new JTextField();
        JTextField timeSlotField = new JTextField();
        JTextField capacityField = new JTextField();

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Section ID:"));
        form.add(idField);
        form.add(new JLabel("Course Code:"));
        form.add(courseCodeField);
        form.add(new JLabel("Lecturer ID:"));
        form.add(lecturerIdField);
        form.add(new JLabel("Time Slot:"));
        form.add(timeSlotField);
        form.add(new JLabel("Capacity:"));
        form.add(capacityField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Section", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String id = idField.getText().trim();
        String courseCode = courseCodeField.getText().trim();
        String lecturerId = lecturerIdField.getText().trim();
        String timeSlotText = timeSlotField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (id.isEmpty() || courseCode.isEmpty() || lecturerId.isEmpty() || timeSlotText.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (containsComma(id, courseCode, lecturerId, timeSlotText, capacityText)) {
            JOptionPane.showMessageDialog(this, "Commas are not allowed in CSV fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer capacity = parseCapacity(capacityText);
        if (capacity == null) {
            return;
        }

        TimeSlot timeSlot;
        try {
            timeSlot = TimeSlot.parse(timeSlotText);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Invalid time slot format: " + ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Section section = new Section(id, courseCode, lecturerId, capacity, timeSlot);
            adminService.createSection(section);
            refreshSections();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Section created successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showUpdateDialog() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int viewRow = sectionsTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a section first.");
            return;
        }

        int modelRow = sectionsTable.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));

        Section existing = adminService.listSections().stream()
                .filter(s -> s.id().equals(id))
                .findFirst()
                .orElse(null);

        if (existing == null) {
            JOptionPane.showMessageDialog(this, "Section not found.", "Error", JOptionPane.ERROR_MESSAGE);
            refreshSections();
            return;
        }

        JTextField idField = new JTextField(existing.id());
        idField.setEditable(false);
        JTextField courseCodeField = new JTextField(existing.courseCode());
        courseCodeField.setEditable(false);
        JTextField lecturerIdField = new JTextField(existing.lecturerId());
        JTextField timeSlotField = new JTextField(formatTimeSlot(existing.timeSlot()));
        timeSlotField.setEditable(false);
        JTextField capacityField = new JTextField(String.valueOf(existing.capacity()));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Section ID:"));
        form.add(idField);
        form.add(new JLabel("Course Code:"));
        form.add(courseCodeField);
        form.add(new JLabel("Lecturer ID:"));
        form.add(lecturerIdField);
        form.add(new JLabel("Time Slot:"));
        form.add(timeSlotField);
        form.add(new JLabel("Capacity:"));
        form.add(capacityField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Section", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String lecturerId = lecturerIdField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (lecturerId.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lecturer ID and capacity are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (containsComma(lecturerId, capacityText)) {
            JOptionPane.showMessageDialog(this, "Commas are not allowed in CSV fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer capacity = parseCapacity(capacityText);
        if (capacity == null) {
            return;
        }

        try {
            adminService.assignLecturer(id, lecturerId);
            adminService.setMaxCapacity(id, capacity);
            refreshSections();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Section updated successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSection() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int viewRow = sectionsTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a section first.");
            return;
        }

        int modelRow = sectionsTable.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete section '" + id + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            adminService.deleteSection(id);
            refreshSections();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Section deleted successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer parseCapacity(String capacityText) {
        try {
            int capacity = Integer.parseInt(capacityText);
            if (capacity <= 0) {
                JOptionPane.showMessageDialog(this, "Capacity must be greater than zero.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return capacity;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacity must be a valid integer.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private String formatTimeSlot(TimeSlot timeSlot) {
        return timeSlot == null ? "" : timeSlot.toString();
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
        button.setPreferredSize(new Dimension(125, 40));
    }
}
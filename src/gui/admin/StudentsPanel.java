package gui.admin;

import model.Role;
import model.User;
import service.AdminService;
import service.exception.AdministrationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

public class StudentsPanel extends JPanel {

    private final AdminService adminService;
    private final Runnable onDataChanged;

    private final JTable studentsTable;
    private final DefaultTableModel tableModel;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField;

    public StudentsPanel() {
        this(null, null);
    }

    public StudentsPanel(AdminService adminService, Runnable onDataChanged) {
        this.adminService = adminService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        String[] columns = {"Student ID", "Username", "Full Name", "Role"};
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
        add(createTopPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshStudents();
    }

    private JPanel createTopPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Students Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Manage university students and their accounts.");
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
        searchField.setBorder(BorderFactory.createTitledBorder("Search Student"));
        searchField.addActionListener(e -> applySearch());

        JButton searchButton = new JButton("Search");
        JButton addButton = new JButton("+ Add Student");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        styleButton(searchButton, new Color(100, 116, 139));
        styleButton(addButton, new Color(37, 99, 235));
        styleButton(updateButton, new Color(16, 185, 129));
        styleButton(deleteButton, new Color(220, 38, 38));

        searchButton.addActionListener(e -> applySearch());
        addButton.addActionListener(e -> showAddDialog());
        updateButton.addActionListener(e -> showUpdateDialog());
        deleteButton.addActionListener(e -> deleteSelectedStudent());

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

    public void refreshStudents() {
        tableModel.setRowCount(0);
        if (adminService == null) {
            return;
        }
        List<User> students = adminService.listUsers().stream()
                .filter(user -> user.role() == Role.STUDENT)
                .toList();

        for (User student : students) {
            tableModel.addRow(new Object[]{
                    student.id(),
                    student.username(),
                    resolveFullName(student),
                    student.role().name()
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
        JTextField usernameField = new JTextField();
        JTextField fullNameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Full Name:"));
        form.add(fullNameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Student", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String id = idField.getText().trim();
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (!validateInputs(id, username, fullName, password)) {
            return;
        }

        try {
            User student = new User(id, username, fullName, password, Role.STUDENT);
            adminService.addUser(student);
            refreshStudents();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Student added successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showUpdateDialog() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int viewRow = studentsTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        int modelRow = studentsTable.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));

        User existing = adminService.listUsers().stream()
                .filter(u -> u.id().equals(id))
                .findFirst()
                .orElse(null);

        if (existing == null) {
            JOptionPane.showMessageDialog(this, "Student not found.", "Error", JOptionPane.ERROR_MESSAGE);
            refreshStudents();
            return;
        }

        JTextField idField = new JTextField(existing.id());
        idField.setEditable(false);
        JTextField usernameField = new JTextField(existing.username());
        JTextField fullNameField = new JTextField(resolveFullName(existing));
        JPasswordField passwordField = new JPasswordField(existing.password());

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Full Name:"));
        form.add(fullNameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Student", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (!validateInputs(id, username, fullName, password)) {
            return;
        }

        try {
            User updated = new User(id, username, fullName, password, Role.STUDENT);
            adminService.updateUser(updated);
            refreshStudents();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Student updated successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedStudent() {
        if (adminService == null) {
            JOptionPane.showMessageDialog(this, "AdminService is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int viewRow = studentsTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        int modelRow = studentsTable.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete student '" + id + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            adminService.deleteUser(id);
            refreshStudents();
            notifyDataChanged();
            JOptionPane.showMessageDialog(this, "Student deleted successfully.");
        } catch (AdministrationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateInputs(String id, String username, String fullName, String password) {
        if (id.isEmpty() || username.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (containsComma(id, username, fullName, password)) {
            JOptionPane.showMessageDialog(this, "Commas are not allowed in CSV fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean containsComma(String... values) {
        for (String value : values) {
            if (value.indexOf(',') >= 0) {
                return true;
            }
        }
        return false;
    }

    private String resolveFullName(User user) {
        // Adjust if your User record/class uses a different accessor name than fullName().
        String name = user.fullName();
        return (name == null || name.isBlank()) ? user.username() : name;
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
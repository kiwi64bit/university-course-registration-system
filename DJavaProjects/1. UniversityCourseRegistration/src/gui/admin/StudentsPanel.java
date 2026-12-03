package gui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.table.TableRowSorter;
import java.util.regex.Pattern;

public class StudentsPanel extends JPanel {

    private JTable studentsTable;
    private DefaultTableModel tableModel;

    public StudentsPanel() {

        setLayout(new BorderLayout(20, 20));

        setBackground(new Color(245, 247, 250));

        setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // 1. Page Header

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Students Management");

        title.setFont(new Font("Arial", Font.BOLD, 26));

        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel(
                "Manage university students and their information."
        );

        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(new BoxLayout(
                titlePanel, BoxLayout.Y_AXIS
        ));

        titlePanel.setBackground(new Color(245, 247, 250));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        // 2. Search and Actions

        JPanel toolbar = new JPanel(new BorderLayout(15, 10));

        toolbar.setBackground(new Color(245, 247, 250));

        JTextField searchField = new JTextField();

        searchField.setPreferredSize(new Dimension(250, 40));

        searchField.setFont(new Font("Arial", Font.PLAIN, 14));

        searchField.setBorder(
                BorderFactory.createTitledBorder("Search Student")
        );

        JButton searchButton = new JButton("Search");

        JButton addButton = new JButton("+ Add Student");

        JButton updateButton = new JButton("Update");

        JButton deleteButton = new JButton("Delete");

        styleButton(searchButton, new Color(100, 116, 139));
        styleButton(addButton, new Color(37, 99, 235));
        styleButton(updateButton, new Color(16, 185, 129));
        styleButton(deleteButton, new Color(220, 38, 38));

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));

        searchPanel.setBackground(new Color(245, 247, 250));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel actionsPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 5)
        );

        actionsPanel.setBackground(new Color(245, 247, 250));

        actionsPanel.add(addButton);
        actionsPanel.add(updateButton);
        actionsPanel.add(deleteButton);

        toolbar.add(searchPanel, BorderLayout.CENTER);
        toolbar.add(actionsPanel, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(15, 20));

        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Student ID",
                "Full Name",
                "Email",
                "Department",
                "Phone"
        };

        tableModel = new DefaultTableModel(columns, 0);

        studentsTable = new JTable(tableModel);

        studentsTable.setRowHeight(40);

        studentsTable.setFont(new Font("Arial", Font.PLAIN, 13));

        studentsTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        studentsTable.getTableHeader().setBackground(
                new Color(226, 232, 240)
        );

        studentsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(studentsTable);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        add(scrollPane, BorderLayout.CENTER);

        // Temporary Demo Data

        tableModel.addRow(new Object[]{
                "1001", "Ahmed Ali",
                "ahmed@email.com", "CS", "01000000001"
        });

        tableModel.addRow(new Object[]{
                "1002", "Mohamed Hassan",
                "mohamed@email.com", "IT", "01000000002"
        });

        tableModel.addRow(new Object[]{
                "1003", "Omar Khaled",
                "omar@email.com", "IS", "01000000003"
        });

        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            TableRowSorter<DefaultTableModel> sorter =
                    new TableRowSorter<>(tableModel);

            studentsTable.setRowSorter(sorter);

            if (keyword.isEmpty()) {

                sorter.setRowFilter(null);

            } else {

                sorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + Pattern.quote(keyword))
                );
            }

        });

        addButton.addActionListener(e -> {

            String id = JOptionPane.showInputDialog("Student ID:");

            String name = JOptionPane.showInputDialog("Student Name:");

            String email = JOptionPane.showInputDialog("Email:");

            String department = JOptionPane.showInputDialog("Department:");

            String phone = JOptionPane.showInputDialog("Phone:");

            if (id != null && name != null && email != null
                    && department != null && phone != null) {

                tableModel.addRow(new Object[]{
                        id, name, email, department, phone
                });

                JOptionPane.showMessageDialog(this, "Student Added Successfully!");

            }

        });

        updateButton.addActionListener(e -> {

            int row = studentsTable.getSelectedRow();

            if (row != -1) {
                row = studentsTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this, "Select a student first!");

            } else {

                JTextField idField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 0)));

                JTextField nameField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 1)));

                JTextField emailField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 2)));

                JTextField departmentField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 3)));

                JTextField phoneField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 4)));

                JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

                panel.add(new JLabel("Student ID:"));
                panel.add(idField);

                panel.add(new JLabel("Full Name:"));
                panel.add(nameField);

                panel.add(new JLabel("Email:"));
                panel.add(emailField);

                panel.add(new JLabel("Department:"));
                panel.add(departmentField);

                panel.add(new JLabel("Phone:"));
                panel.add(phoneField);

                int result = JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Update Student",
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (result == JOptionPane.OK_OPTION) {

                    tableModel.setValueAt(idField.getText(), row, 0);
                    tableModel.setValueAt(nameField.getText(), row, 1);
                    tableModel.setValueAt(emailField.getText(), row, 2);
                    tableModel.setValueAt(departmentField.getText(), row, 3);
                    tableModel.setValueAt(phoneField.getText(), row, 4);

                    JOptionPane.showMessageDialog(this, "Student Updated!");
                }
            }
        });

        deleteButton.addActionListener(e -> {

            int row = studentsTable.getSelectedRow();

            if (row != -1) {
                row = studentsTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this, "Select a student first!");

            } else {

                int result = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this student?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                );

                if (result == JOptionPane.YES_OPTION) {

                    tableModel.removeRow(row);

                    JOptionPane.showMessageDialog(this, "Student Deleted!");

                }
            }

        });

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
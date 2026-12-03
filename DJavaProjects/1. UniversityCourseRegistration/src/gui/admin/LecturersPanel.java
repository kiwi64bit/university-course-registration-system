package gui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import javax.swing.table.TableRowSorter;

public class LecturersPanel extends JPanel {

    public LecturersPanel() {

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Lecturers Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search Lecturer:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Lecturer ID",
                "Full Name",
                "Email",
                "Department",
                "Phone"
        };

        DefaultTableModel tableModel =
                new DefaultTableModel(columns, 0);

        JTable lecturersTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(lecturersTable);

        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Lecturer");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {

            JTextField idField = new JTextField();
            JTextField nameField = new JTextField();
            JTextField emailField = new JTextField();
            JTextField departmentField = new JTextField();
            JTextField phoneField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

            panel.add(new JLabel("Lecturer ID:"));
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
                    "Add New Lecturer",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                if (idField.getText().trim().isEmpty()
                        || nameField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(this,
                            "Lecturer ID and Name are required!");

                } else {

                    tableModel.addRow(new Object[]{
                            idField.getText(),
                            nameField.getText(),
                            emailField.getText(),
                            departmentField.getText(),
                            phoneField.getText()
                    });

                    JOptionPane.showMessageDialog(this, "Lecturer Added!");
                }
            }
        });

        updateButton.addActionListener(e -> {

            int row = lecturersTable.getSelectedRow();

            if (row != -1) {
                row = lecturersTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a lecturer first!");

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

                panel.add(new JLabel("Lecturer ID:"));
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
                        "Update Lecturer",
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (result == JOptionPane.OK_OPTION) {

                    tableModel.setValueAt(idField.getText(), row, 0);
                    tableModel.setValueAt(nameField.getText(), row, 1);
                    tableModel.setValueAt(emailField.getText(), row, 2);
                    tableModel.setValueAt(departmentField.getText(), row, 3);
                    tableModel.setValueAt(phoneField.getText(), row, 4);

                    JOptionPane.showMessageDialog(this,
                            "Lecturer Updated!");
                }
            }
        });

        deleteButton.addActionListener(e -> {

            int row = lecturersTable.getSelectedRow();

            if (row != -1) {
                row = lecturersTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a lecturer first!");

            } else {

                int result = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this lecturer?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                );

                if (result == JOptionPane.YES_OPTION) {

                    tableModel.removeRow(row);

                    JOptionPane.showMessageDialog(this,
                            "Lecturer Deleted!");
                }
            }
        });

        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            TableRowSorter<DefaultTableModel> sorter =
                    new TableRowSorter<>(tableModel);

            lecturersTable.setRowSorter(sorter);

            if (keyword.isEmpty()) {

                sorter.setRowFilter(null);

            } else {

                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + java.util.regex.Pattern.quote(keyword)
                        )
                );
            }

        });


    }
}

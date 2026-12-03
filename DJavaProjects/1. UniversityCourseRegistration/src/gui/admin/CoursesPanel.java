package gui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.table.TableRowSorter;
import java.util.regex.Pattern;

public class CoursesPanel extends JPanel {

    public CoursesPanel() {

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Courses Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Course ID",
                "Course Name",
                "Credit Hours",
                "Department",
                "Lecturer"
        };

        // Table Model
        DefaultTableModel tableModel =
                new DefaultTableModel(columns, 0);

        JTable coursesTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(coursesTable);

        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Course");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add Course
        addButton.addActionListener(e -> {

            JTextField idField = new JTextField();
            JTextField nameField = new JTextField();
            JTextField hoursField = new JTextField();
            JTextField departmentField = new JTextField();
            JTextField lecturerField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

            panel.add(new JLabel("Course ID:"));
            panel.add(idField);

            panel.add(new JLabel("Course Name:"));
            panel.add(nameField);

            panel.add(new JLabel("Credit Hours:"));
            panel.add(hoursField);

            panel.add(new JLabel("Department:"));
            panel.add(departmentField);

            panel.add(new JLabel("Lecturer:"));
            panel.add(lecturerField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Add New Course",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                if (idField.getText().trim().isEmpty()
                        || nameField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(this,
                            "Course ID and Name are required!");

                } else {

                    tableModel.addRow(new Object[]{
                            idField.getText(),
                            nameField.getText(),
                            hoursField.getText(),
                            departmentField.getText(),
                            lecturerField.getText()
                    });

                    JOptionPane.showMessageDialog(this, "Course Added!");
                }
            }
        });

        // Update Course
        updateButton.addActionListener(e -> {

            int row = coursesTable.getSelectedRow();

            if (row != -1) {
                row = coursesTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a course first!");

            } else {

                JTextField idField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 0)));

                JTextField nameField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 1)));

                JTextField hoursField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 2)));

                JTextField departmentField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 3)));

                JTextField lecturerField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 4)));

                JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));

                panel.add(new JLabel("Course ID:"));
                panel.add(idField);

                panel.add(new JLabel("Course Name:"));
                panel.add(nameField);

                panel.add(new JLabel("Credit Hours:"));
                panel.add(hoursField);

                panel.add(new JLabel("Department:"));
                panel.add(departmentField);

                panel.add(new JLabel("Lecturer:"));
                panel.add(lecturerField);

                int result = JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Update Course",
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (result == JOptionPane.OK_OPTION) {

                    tableModel.setValueAt(idField.getText(), row, 0);
                    tableModel.setValueAt(nameField.getText(), row, 1);
                    tableModel.setValueAt(hoursField.getText(), row, 2);
                    tableModel.setValueAt(departmentField.getText(), row, 3);
                    tableModel.setValueAt(lecturerField.getText(), row, 4);

                    JOptionPane.showMessageDialog(this,
                            "Course Updated!");
                }
            }
        });

        // Delete Course
        deleteButton.addActionListener(e -> {

            int row = coursesTable.getSelectedRow();

            if (row != -1) {
                row = coursesTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a course first!");

            } else {

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this course?",
                        "Delete Course",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {

                    tableModel.removeRow(row);

                    JOptionPane.showMessageDialog(this,
                            "Course Deleted!");
                }
            }
        });

        // Search Course
        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            TableRowSorter<DefaultTableModel> sorter =
                    new TableRowSorter<>(tableModel);

            coursesTable.setRowSorter(sorter);

            if (keyword.isEmpty()) {

                sorter.setRowFilter(null);

            } else {

                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(keyword)
                        )
                );
            }
        });

    }
}
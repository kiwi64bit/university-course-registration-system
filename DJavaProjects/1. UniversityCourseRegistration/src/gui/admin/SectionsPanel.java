package gui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.table.TableRowSorter;
import java.util.regex.Pattern;

public class SectionsPanel extends JPanel {

    public SectionsPanel() {

        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Sections Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search Section:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Section ID",
                "Course Name",
                "Lecturer",
                "Room",
                "Schedule",
                "Maximum Capacity"
        };

        DefaultTableModel tableModel =
                new DefaultTableModel(columns, 0);

        JTable sectionsTable = new JTable(tableModel);

        JScrollPane scrollPane =
                new JScrollPane(sectionsTable);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Section");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add Section
        addButton.addActionListener(e -> {

            JTextField idField = new JTextField();
            JTextField courseField = new JTextField();
            JTextField lecturerField = new JTextField();
            JTextField roomField = new JTextField();
            JTextField scheduleField = new JTextField();
            JTextField capacityField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

            panel.add(new JLabel("Section ID:"));
            panel.add(idField);

            panel.add(new JLabel("Course Name:"));
            panel.add(courseField);

            panel.add(new JLabel("Lecturer:"));
            panel.add(lecturerField);

            panel.add(new JLabel("Room:"));
            panel.add(roomField);

            panel.add(new JLabel("Schedule:"));
            panel.add(scheduleField);

            panel.add(new JLabel("Maximum Capacity:"));
            panel.add(capacityField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Add New Section",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                if (idField.getText().trim().isEmpty()
                        || courseField.getText().trim().isEmpty()
                        || capacityField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(this,
                            "Please fill in the required fields!");

                } else {

                    try {

                        int capacity = Integer.parseInt(capacityField.getText());

                        if (capacity <= 0) {

                            JOptionPane.showMessageDialog(this,
                                    "Capacity must be greater than zero!");

                        } else {

                            tableModel.addRow(new Object[]{
                                    idField.getText(),
                                    courseField.getText(),
                                    lecturerField.getText(),
                                    roomField.getText(),
                                    scheduleField.getText(),
                                    capacity
                            });

                            JOptionPane.showMessageDialog(this,
                                    "Section Added!");
                        }

                    } catch (NumberFormatException ex) {

                        JOptionPane.showMessageDialog(this,
                                "Capacity must be a valid number!");
                    }
                }
            }
        });

        updateButton.addActionListener(e -> {

            int row = sectionsTable.getSelectedRow();

            if (row != -1) {
                row = sectionsTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a section first!");

            } else {

                JTextField idField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 0)));

                JTextField courseField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 1)));

                JTextField lecturerField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 2)));

                JTextField roomField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 3)));

                JTextField scheduleField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 4)));

                JTextField capacityField = new JTextField(
                        String.valueOf(tableModel.getValueAt(row, 5)));

                JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

                panel.add(new JLabel("Section ID:"));
                panel.add(idField);

                panel.add(new JLabel("Course Name:"));
                panel.add(courseField);

                panel.add(new JLabel("Lecturer:"));
                panel.add(lecturerField);

                panel.add(new JLabel("Room:"));
                panel.add(roomField);

                panel.add(new JLabel("Schedule:"));
                panel.add(scheduleField);

                panel.add(new JLabel("Maximum Capacity:"));
                panel.add(capacityField);

                int result = JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Update Section",
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (result == JOptionPane.OK_OPTION) {

                    try {

                        int capacity = Integer.parseInt(
                                capacityField.getText().trim());

                        if (capacity <= 0) {

                            JOptionPane.showMessageDialog(this,
                                    "Capacity must be greater than zero!");

                        } else {

                            tableModel.setValueAt(idField.getText(), row, 0);
                            tableModel.setValueAt(courseField.getText(), row, 1);
                            tableModel.setValueAt(lecturerField.getText(), row, 2);
                            tableModel.setValueAt(roomField.getText(), row, 3);
                            tableModel.setValueAt(scheduleField.getText(), row, 4);
                            tableModel.setValueAt(capacity, row, 5);

                            JOptionPane.showMessageDialog(this,
                                    "Section Updated!");
                        }

                    } catch (NumberFormatException ex) {

                        JOptionPane.showMessageDialog(this,
                                "Capacity must be a valid number!");
                    }
                }
            }
        });

        deleteButton.addActionListener(e -> {

            int row = sectionsTable.getSelectedRow();

            if (row != -1) {
                row = sectionsTable.convertRowIndexToModel(row);
            }

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Select a section first!");

            } else {

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this section?",
                        "Delete Section",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {

                    tableModel.removeRow(row);

                    JOptionPane.showMessageDialog(this,
                            "Section Deleted!");
                }
            }
        });

        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            TableRowSorter<DefaultTableModel> sorter =
                    new TableRowSorter<>(tableModel);

            sectionsTable.setRowSorter(sorter);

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
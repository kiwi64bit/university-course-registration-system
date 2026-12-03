package gui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportsPanel extends JPanel {

    public ReportsPanel() {

        setLayout(new BorderLayout(10, 10));

        // Page Title
        JLabel title = new JLabel("Reports Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Table Columns
        String[] columns = {
                "Report ID",
                "Report Name",
                "Description"
        };

        DefaultTableModel tableModel =
                new DefaultTableModel(columns, 0);

        JTable reportsTable = new JTable(tableModel);

        JScrollPane scrollPane =
                new JScrollPane(reportsTable);

        add(scrollPane, BorderLayout.CENTER);

        // View Report Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton viewButton = new JButton("View Report");

        buttonPanel.add(viewButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Sample Reports
        tableModel.addRow(new Object[]{
                "1", "Students Report", "View student information"
        });

        tableModel.addRow(new Object[]{
                "2", "Lecturers Report", "View lecturer information"
        });

        tableModel.addRow(new Object[]{
                "3", "Courses Report", "View course information"
        });

        tableModel.addRow(new Object[]{
                "4", "Sections Report", "View section information"
        });

        // View Report Action
        viewButton.addActionListener(e -> {

            int row = reportsTable.getSelectedRow();

            if (row == -1) {

                JOptionPane.showMessageDialog(this,
                        "Please select a report first!");

            } else {

                String reportName = String.valueOf(
                        tableModel.getValueAt(row, 1));

                String description = String.valueOf(
                        tableModel.getValueAt(row, 2));

                JOptionPane.showMessageDialog(
                        this,
                        "Report Name: " + reportName
                                + "\nDescription: " + description,
                        "Report Details",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
    }
}
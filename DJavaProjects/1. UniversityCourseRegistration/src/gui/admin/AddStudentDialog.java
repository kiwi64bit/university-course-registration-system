package gui.admin;

import javax.swing.*;
import java.awt.*;

public class AddStudentDialog extends JDialog {

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;

    private JPasswordField passwordField;

    private JComboBox<String> departmentBox;

    public AddStudentDialog(JFrame parent) {

        super(parent, "Add New Student", true);

        setSize(450, 550);

        setLocationRelativeTo(parent);

        setLayout(new BorderLayout());

        // Main Panel

        JPanel formPanel = new JPanel(
                new GridLayout(6, 2, 10, 15)
        );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        formPanel.setBackground(Color.WHITE);

        // Student ID

        formPanel.add(new JLabel("Student ID:"));

        idField = new JTextField();

        formPanel.add(idField);

        // Full Name

        formPanel.add(new JLabel("Full Name:"));

        nameField = new JTextField();

        formPanel.add(nameField);

        // Email

        formPanel.add(new JLabel("Email:"));

        emailField = new JTextField();

        formPanel.add(emailField);

        // Password

        formPanel.add(new JLabel("Password:"));

        passwordField = new JPasswordField();

        formPanel.add(passwordField);

        // Phone

        formPanel.add(new JLabel("Phone:"));

        phoneField = new JTextField();

        formPanel.add(phoneField);

        // Department

        formPanel.add(new JLabel("Department:"));

        String[] departments = {
                "Computer Science",
                "Information Technology",
                "Information Systems",
                "Artificial Intelligence"
        };

        departmentBox = new JComboBox<>(departments);

        formPanel.add(departmentBox);

        add(formPanel, BorderLayout.CENTER);

        // Buttons

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton saveButton = new JButton("Save");

        JButton cancelButton = new JButton("Cancel");

        buttonPanel.add(saveButton);

        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Save Action

        saveButton.addActionListener(e -> {

            String id = idField.getText();

            String name = nameField.getText();

            String email = emailField.getText();

            String password = new String(
                    passwordField.getPassword()
            );

            String phone = phoneField.getText();

            String department =
                    departmentBox.getSelectedItem().toString();

            if (id.isEmpty() || name.isEmpty() ||
                    email.isEmpty() || password.isEmpty() ||
                    phone.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all fields!"
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Student Added Successfully!"
            );

            dispose();

        });

        // Cancel Action

        cancelButton.addActionListener(e -> dispose());

    }
}
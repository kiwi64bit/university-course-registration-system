package gui.student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MyProfilePanel extends JPanel {

    JTextField nameField;
    JTextField emailField;
    JTextField phoneField;

    public MyProfilePanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 251));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(35, 45, 65));

        JLabel subtitle = new JLabel("Manage your personal information");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Profile Card
        JPanel card = new JPanel(new BorderLayout(25, 30));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(30, 35, 30, 35));

        // Profile Information
        JPanel profileHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        profileHeader.setOpaque(false);

        JLabel avatar = new JLabel("AA", SwingConstants.CENTER);
        avatar.setFont(new Font("Arial", Font.BOLD, 22));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(65, 105, 180));
        avatar.setPreferredSize(new Dimension(65, 65));

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 5));
        info.setOpaque(false);

        JLabel studentName = new JLabel("Ahmed Ali");
        studentName.setFont(new Font("Arial", Font.BOLD, 20));
        studentName.setForeground(new Color(35, 45, 65));

        JLabel studentRole = new JLabel("Student Account");
        studentRole.setFont(new Font("Arial", Font.PLAIN, 13));
        studentRole.setForeground(Color.GRAY);

        info.add(studentName);
        info.add(studentRole);

        profileHeader.add(avatar);
        profileHeader.add(info);

        card.add(profileHeader, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridLayout(4, 1, 20, 0));
        form.setOpaque(false);

        JTextField idField = createField("1001");
        idField.setEditable(false);
        idField.setBackground(new Color(240, 242, 245));

        nameField = createField("Ahmed Ali");
        emailField = createField("ahmed@email.com");
        phoneField = createField("01000000001");

        form.add(createInput("Student ID", idField));
        form.add(createInput("Full Name", nameField));
        form.add(createInput("Email Address", emailField));
        form.add(createInput("Phone Number", phoneField));

        card.add(form, BorderLayout.CENTER);

        // Save Button
        JButton saveButton = new JButton("Save Changes");

        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBackground(new Color(65, 105, 180));
        saveButton.setFocusPainted(false);
        saveButton.setBorder(new EmptyBorder(12, 25, 12, 25));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);

        card.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(card);

        add(centerPanel, BorderLayout.CENTER);

        // Save Action
        saveButton.addActionListener(e -> {

            if (nameField.getText().trim().isEmpty()
                    || emailField.getText().trim().isEmpty()
                    || phoneField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please fill in all fields.");

                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Profile updated successfully!");
        });
    }

    // Create Text Field
    private JTextField createField(String value) {

        JTextField field = new JTextField(value);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(new Color(45, 55, 75));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235)),
                new EmptyBorder(10, 12, 10, 12)
        ));

        return field;
    }

    // Create Input with Label
    private JPanel createInput(String labelText, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);

        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(65, 75, 95));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }
}
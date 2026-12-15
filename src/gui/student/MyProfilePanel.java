package gui.student;

import service.AuthService;
import service.exception.AuthException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MyProfilePanel extends JPanel {

    private final AuthService authService;
    private final Runnable onProfileUpdated;

    private final JLabel avatarLabel;
    private final JLabel studentNameLabel;
    private final JLabel studentRoleLabel;

    private final JTextField idField;
    private final JTextField usernameField;
    private final JTextField nameField;
    private final JPasswordField newPasswordField;
    private final JPasswordField confirmPasswordField;

    public MyProfilePanel(AuthService authService, Runnable onProfileUpdated) {
        this.authService = authService;
        this.onProfileUpdated = onProfileUpdated;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(35, 45, 65));

        JLabel subtitle = new JLabel("Update your username, full name, or password");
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

        // Profile Information Header
        JPanel profileHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        profileHeader.setOpaque(false);

        avatarLabel = new JLabel("ST", SwingConstants.CENTER);
        avatarLabel.setFont(new Font("Arial", Font.BOLD, 22));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(new Color(65, 105, 180));
        avatarLabel.setPreferredSize(new Dimension(65, 65));

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 5));
        info.setOpaque(false);

        studentNameLabel = new JLabel("Student");
        studentNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        studentNameLabel.setForeground(new Color(35, 45, 65));

        studentRoleLabel = new JLabel("Student Account");
        studentRoleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        studentRoleLabel.setForeground(Color.GRAY);

        info.add(studentNameLabel);
        info.add(studentRoleLabel);

        profileHeader.add(avatarLabel);
        profileHeader.add(info);
        card.add(profileHeader, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridLayout(5, 1, 0, 14));
        form.setOpaque(false);

        idField = createTextField("");
        idField.setEditable(false);
        idField.setBackground(new Color(240, 242, 245));

        usernameField = createTextField("");
        nameField = createTextField("");
        newPasswordField = createPasswordField();
        confirmPasswordField = createPasswordField();

        form.add(createInput("Student ID", idField));
        form.add(createInput("Username", usernameField));
        form.add(createInput("Full Name", nameField));
        form.add(createInput("New Password (leave blank to keep current)", newPasswordField));
        form.add(createInput("Confirm New Password", confirmPasswordField));
        card.add(form, BorderLayout.CENTER);

        // Save Button
        JButton saveButton = new JButton("Save Changes");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBackground(new Color(65, 105, 180));
        saveButton.setFocusPainted(false);
        saveButton.setBorder(new EmptyBorder(12, 25, 12, 25));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.addActionListener(_ -> handleSave());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(card);
        add(centerPanel, BorderLayout.CENTER);

        refreshProfile();
    }

    public void refreshProfile() {
        newPasswordField.setText("");
        confirmPasswordField.setText("");

        if (authService == null || authService.getCurrentUser() == null) {
            idField.setText("");
            usernameField.setText("");
            nameField.setText("");
            studentNameLabel.setText("Guest");
            studentRoleLabel.setText("Student Account");
            avatarLabel.setText("ST");
            return;
        }

        var user = authService.getCurrentUser();
        String id = user.id() != null ? user.id() : "";
        String username = user.username() != null ? user.username() : "";
        String fullName = (user.fullName() != null && !user.fullName().isBlank()) ? user.fullName().trim() : username;

        idField.setText(id);
        usernameField.setText(username);
        nameField.setText(fullName);

        studentNameLabel.setText(fullName.isBlank() ? "Student" : fullName);
        studentRoleLabel.setText(user.role() != null ? user.role().toString() + " Account" : "Student Account");
        avatarLabel.setText(buildInitials(fullName));
    }

    private void handleSave() {
        if (authService == null || authService.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "No active session found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String userId = authService.getCurrentUser().id();
        String updatedUsername = usernameField.getText().trim();
        String updatedName = nameField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (updatedUsername.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username cannot be empty.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (updatedName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Full name cannot be empty.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String passwordToSave = null;
        boolean wantsPasswordChange = !newPassword.isEmpty() || !confirmPassword.isEmpty();
        if (wantsPasswordChange) {
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Passwords do not match.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            if (newPassword.isBlank()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password cannot be blank.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            passwordToSave = newPassword;
        }

        try {
            authService.updateProfile(userId, updatedName, updatedUsername, passwordToSave);
            refreshProfile();
            if (onProfileUpdated != null) {
                onProfileUpdated.run();
            }
            JOptionPane.showMessageDialog(this, "Profile updated successfully.");
        } catch (AuthException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String buildInitials(String name) {
        if (name == null || name.isBlank()) {
            return "ST";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    private JTextField createTextField(String value) {
        JTextField field = new JTextField(value);
        styleInput(field);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInput(field);
        return field;
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(new Color(45, 55, 75));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                new EmptyBorder(10, 12, 10, 12)
        ));
    }

    private JPanel createInput(String labelText, JComponent field) {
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
package gui.auth;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPanel extends JPanel {

    JTextField usernameField;
    JPasswordField passwordField;
    JComboBox<String> roleCombo;

    private LoginListener loginListener;

    public interface LoginListener {
        void onLogin(String username, String role);
    }

    public void setLoginListener(LoginListener listener) {
        this.loginListener = listener;
    }

    public LoginPanel() {

        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251));

        JPanel card = new JPanel(new GridLayout(6, 1, 10, 12));

        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(35, 40, 35, 40));
        card.setPreferredSize(new Dimension(400, 470));

        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(35, 45, 65));

        JLabel subtitle = new JLabel(
                "University Course Registration System",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(Color.GRAY);

        usernameField = new JTextField();
        styleField(usernameField);

        passwordField = new JPasswordField();
        styleField(passwordField);

        roleCombo = new JComboBox<>(new String[]{
                "Admin", "Student", "Lecturer"
        });

        roleCombo.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton loginButton = new JButton("Login");

        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(new Color(65, 105, 180));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 8));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        card.add(titlePanel);
        card.add(createFieldPanel("Username", usernameField));
        card.add(createFieldPanel("Password", passwordField));
        card.add(createFieldPanel("Login As", roleCombo));
        card.add(loginButton);

        JLabel footer = new JLabel(
                "University Management System",
                SwingConstants.CENTER
        );

        footer.setForeground(Color.GRAY);
        footer.setFont(new Font("Arial", Font.PLAIN, 11));

        card.add(footer);

        add(card);

        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please enter username and password.");

                return;
            }

            String role = roleCombo.getSelectedItem().toString();

            if (loginListener != null) {
                loginListener.onLogin(username, role);
            }
        });
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                new EmptyBorder(10, 10, 10, 10)
        ));
    }

    private JPanel createFieldPanel(String labelText, JComponent field) {

        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }
}
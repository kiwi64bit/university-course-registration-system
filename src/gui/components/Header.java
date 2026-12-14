package gui.components;

import javax.swing.*;
import java.awt.*;

public class Header extends JPanel {

    private final JLabel pageTitle;
    private final JLabel usernameLabel;
    private final JLabel roleLabel;
    private final JLabel profileLabel;

    public Header() {
        setPreferredSize(new Dimension(970, 75));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        pageTitle = createPageTitleLabel();
        add(pageTitle, BorderLayout.WEST);

        usernameLabel = new JLabel("User");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));

        roleLabel = new JLabel("Role");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        roleLabel.setForeground(Color.GRAY);

        profileLabel = createProfileLabel();
        add(createUserPanel(), BorderLayout.EAST);
    }

    private JLabel createPageTitleLabel() {
        JLabel label = new JLabel("Dashboard");
        label.setFont(new Font("Arial", Font.ITALIC, 22));
        label.setForeground(new Color(30, 41, 59));
        label.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));
        return label;
    }

    private JLabel createProfileLabel() {
        JLabel label = new JLabel("U");
        label.setPreferredSize(new Dimension(35, 35));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(219, 234, 254));
        label.setForeground(new Color(37, 99, 235));
        label.setFont(new Font("Arial", Font.BOLD, 16));
        return label;
    }

    private JPanel createUserPanel() {
        JPanel userInfo = new JPanel(new GridLayout(2, 1));
        userInfo.setBackground(Color.WHITE);
        userInfo.add(usernameLabel);
        userInfo.add(roleLabel);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        userPanel.setBackground(Color.WHITE);
        userPanel.add(userInfo);
        userPanel.add(profileLabel);
        return userPanel;
    }

    public void setPageTitle(String title) {
        pageTitle.setText(title == null || title.isBlank() ? "Dashboard" : title);
    }

    public void setUserInfo(String name, String userRole) {
        String safeName = (name == null || name.isBlank()) ? "User" : name.trim();
        String safeRole = (userRole == null || userRole.isBlank()) ? "Role" : userRole.trim();

        usernameLabel.setText(safeName);
        roleLabel.setText(safeRole);
        profileLabel.setText(getInitials(safeName));
    }

    private String getInitials(String username) {
        if (username == null || username.isBlank()) {
            return "U";
        }
        String trimmed = username.trim();
        String[] parts = trimmed.split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return trimmed.substring(0, 1).toUpperCase();
    }
}
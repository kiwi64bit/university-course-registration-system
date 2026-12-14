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

        // Page Title
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Arial", Font.ITALIC, 22));
        pageTitle.setForeground(new Color(30, 41, 59));
        pageTitle.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));
        add(pageTitle, BorderLayout.WEST);

        // User Information
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        userPanel.setBackground(Color.WHITE);

        usernameLabel = new JLabel("User");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));

        roleLabel = new JLabel("Role");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        roleLabel.setForeground(Color.GRAY);

        JPanel userInfo = new JPanel(new GridLayout(2, 1));
        userInfo.setBackground(Color.WHITE);

        userInfo.add(usernameLabel);
        userInfo.add(roleLabel);

        profileLabel = new JLabel("U");
        profileLabel.setPreferredSize(new Dimension(35, 35));
        profileLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profileLabel.setOpaque(true);
        profileLabel.setBackground(new Color(219, 234, 254));
        profileLabel.setForeground(new Color(37, 99, 235));
        profileLabel.setFont(new Font("Arial", Font.BOLD, 16));

        userPanel.add(userInfo);
        userPanel.add(profileLabel);

        add(userPanel, BorderLayout.EAST);
    }

    public void setPageTitle(String title) {
        pageTitle.setText(title);
    }

    public void setUserInfo(String name, String userRole) {
        usernameLabel.setText(name);
        roleLabel.setText(userRole);
        profileLabel.setText(getInitials(name));
    }

    private String getInitials(String username) {
        return username.substring(0, 1).toUpperCase();
    }
}
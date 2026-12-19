package view;

import components.UIUtils;
import model.User;
import service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;

/**
 * Module 1: Modern Login Window with MySQL authentication and SHA-256 verification.
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("MediCare HMS - Sign In");
        setSize(880, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Left Branding Panel
        JPanel brandPanel = new JPanel(new GridBagLayout());
        brandPanel.setBackground(UIUtils.NAVY);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JPanel brandContent = new JPanel();
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        brandContent.setOpaque(false);

        JPanel logoBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIUtils.TEAL);
                g2.fillRoundRect(0, 0, 52, 52, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(22, 12, 8, 28, 3, 3);
                g2.fillRoundRect(12, 22, 28, 8, 3, 3);
                g2.dispose();
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(52, 52));
        logoBadge.setMaximumSize(new Dimension(52, 52));
        logoBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("MediCare HMS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Hospital Management System");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        subtitle.setForeground(new Color(94, 234, 212));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='width:280px; line-height:1.5;'>"
                + "Streamlined administration for patient records, doctor schedules, "
                + "appointments, and billing.</div></html>");
        desc.setFont(UIUtils.FONT_REGULAR);
        desc.setForeground(new Color(203, 213, 225));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel demoHint = new JLabel("Demo Credentials: admin / admin123");
        demoHint.setFont(UIUtils.FONT_SMALL);
        demoHint.setForeground(new Color(148, 163, 184));
        demoHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandContent.add(logoBadge);
        brandContent.add(Box.createVerticalStrut(18));
        brandContent.add(title);
        brandContent.add(Box.createVerticalStrut(6));
        brandContent.add(subtitle);
        brandContent.add(Box.createVerticalStrut(16));
        brandContent.add(desc);
        brandContent.add(Box.createVerticalStrut(28));
        brandContent.add(demoHint);
        brandPanel.add(brandContent);
        add(brandPanel);

        // Right Login Form Panel
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel loginHeader = new JLabel("Welcome Back");
        loginHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        loginHeader.setForeground(UIUtils.TEXT_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        formContainer.add(loginHeader, gbc);

        JLabel loginSub = new JLabel("Sign in to continue to your dashboard");
        loginSub.setFont(UIUtils.FONT_REGULAR);
        loginSub.setForeground(UIUtils.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        formContainer.add(loginSub, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(UIUtils.createFormLabel("USERNAME"), gbc);

        usernameField = UIUtils.createStyledTextField(20);
        usernameField.setPreferredSize(new Dimension(300, 40));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        formContainer.add(usernameField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(UIUtils.createFormLabel("PASSWORD"), gbc);

        passwordField = UIUtils.createStyledPasswordField(20);
        passwordField.setPreferredSize(new Dimension(300, 40));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(passwordField, gbc);

        JCheckBox showPasswordCheck = new JCheckBox("Show password");
        showPasswordCheck.setBackground(Color.WHITE);
        showPasswordCheck.setFont(UIUtils.FONT_SMALL);
        showPasswordCheck.setForeground(UIUtils.TEXT_MUTED);
        showPasswordCheck.setFocusPainted(false);
        char defaultEcho = passwordField.getEchoChar();
        showPasswordCheck.addActionListener(e ->
                passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : defaultEcho)
        );
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        formContainer.add(showPasswordCheck, gbc);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(UIUtils.FONT_SMALL);
        statusLabel.setForeground(UIUtils.DANGER);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 12, 0);
        formContainer.add(statusLabel, gbc);

        JButton loginButton = UIUtils.createPrimaryButton("Sign In");
        loginButton.setPreferredSize(new Dimension(300, 42));
        loginButton.addActionListener(e -> handleLogin());
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 0, 0);
        formContainer.add(loginButton, gbc);

        getRootPane().setDefaultButton(loginButton);
        add(formContainer, BorderLayout.CENTER);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.authenticate(username, password);
            if (user != null) {
                dispose();
                DashboardFrame dashboard = new DashboardFrame(user);
                dashboard.setVisible(true);
            } else {
                statusLabel.setText("Invalid username or password.");
            }
        } catch (IllegalArgumentException ex) {
            statusLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            statusLabel.setText("Cannot connect to MySQL database.");
            UIUtils.showError(this,
                    "Unable to connect to MySQL database.\n"
                  + "Ensure MySQL is running and 'hospital_management' exists.\n\nDetails: " + ex.getMessage());
        }
    }
}

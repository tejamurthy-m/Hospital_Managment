package view;

import components.UIUtils;
import model.User;
import service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

/**
 * Module 1: Login Window with MySQL authentication and SHA-256 verification.
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Hospital Management System - Login");
        setSize(820, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Left Branding Panel
        JPanel brandPanel = new JPanel(new GridBagLayout());
        brandPanel.setBackground(UIUtils.NAVY);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel brandText = new JPanel(new GridLayout(4, 1, 0, 10));
        brandText.setOpaque(false);

        JLabel title = new JLabel("MediCare HMS", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Hospital Management System", SwingConstants.LEFT);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(94, 234, 212));

        JLabel desc = new JLabel("<html>Manage Patients, Doctors, Appointments<br>and Billing seamlessly with MySQL.</html>");
        desc.setFont(UIUtils.FONT_REGULAR);
        desc.setForeground(new Color(203, 213, 225));

        JLabel demoHint = new JLabel("Default Login: admin / admin123");
        demoHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        demoHint.setForeground(new Color(148, 163, 184));

        brandText.add(title);
        brandText.add(subtitle);
        brandText.add(desc);
        brandText.add(demoHint);
        brandPanel.add(brandText);
        add(brandPanel);

        // Right Login Form Panel
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel loginHeader = new JLabel("Sign In");
        loginHeader.setFont(UIUtils.FONT_TITLE);
        loginHeader.setForeground(UIUtils.TEXT_DARK);
        gbc.gridy = 0;
        formContainer.add(loginHeader, gbc);

        JLabel loginSub = new JLabel("Enter your credentials to access the dashboard");
        loginSub.setFont(UIUtils.FONT_REGULAR);
        loginSub.setForeground(UIUtils.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        formContainer.add(loginSub, gbc);

        gbc.insets = new Insets(6, 0, 4, 0);
        gbc.gridy = 2;
        formContainer.add(UIUtils.createFormLabel("Username"), gbc);

        usernameField = UIUtils.createStyledTextField(20);
        usernameField.setPreferredSize(new Dimension(280, 38));
        gbc.gridy = 3;
        formContainer.add(usernameField, gbc);

        gbc.gridy = 4;
        formContainer.add(UIUtils.createFormLabel("Password"), gbc);

        passwordField = UIUtils.createStyledPasswordField(20);
        passwordField.setPreferredSize(new Dimension(280, 38));
        gbc.gridy = 5;
        formContainer.add(passwordField, gbc);

        JCheckBox showPasswordCheck = new JCheckBox("Show Password");
        showPasswordCheck.setBackground(Color.WHITE);
        showPasswordCheck.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheck.setForeground(UIUtils.TEXT_MUTED);
        char defaultEcho = passwordField.getEchoChar();
        showPasswordCheck.addActionListener(e ->
                passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : defaultEcho)
        );
        gbc.gridy = 6;
        formContainer.add(showPasswordCheck, gbc);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(UIUtils.DANGER);
        gbc.gridy = 7;
        formContainer.add(statusLabel, gbc);

        JButton loginButton = UIUtils.createPrimaryButton("Login to Dashboard");
        loginButton.setPreferredSize(new Dimension(280, 42));
        loginButton.addActionListener(e -> handleLogin());
        gbc.gridy = 8;
        gbc.insets = new Insets(10, 0, 0, 0);
        formContainer.add(loginButton, gbc);

        // Allow pressing Enter to submit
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
                UIUtils.showError(this, "Invalid username or password. Please try again.");
            }
        } catch (IllegalArgumentException ex) {
            statusLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            statusLabel.setText("Database connection failed.");
            UIUtils.showError(this,
                    "Unable to connect to MySQL database.\n"
                  + "Ensure MySQL is running and 'hospital_management' exists.\n\nDetails: " + ex.getMessage());
        }
    }
}

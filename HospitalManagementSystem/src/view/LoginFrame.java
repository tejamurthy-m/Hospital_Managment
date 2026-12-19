package view;

import components.UIStyle;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Module 1: Login Frame with MySQL-backed SHA-256 authentication.
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Hospital Management System - Login");
        setSize(460, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_LIGHT);

        // Header Banner
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(UIStyle.NAVY);
        header.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("City Care Hospital");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.WHITE);

        JLabel subtitle = new JLabel("Staff Administration Portal");
        subtitle.setFont(UIStyle.FONT_BODY);
        subtitle.setForeground(new Color(186, 200, 220));

        header.add(title);
        header.add(subtitle);

        // Form Card
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIStyle.WHITE);
        formPanel.setBorder(new EmptyBorder(24, 32, 24, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(UIStyle.FONT_BOLD);
        userLbl.setForeground(UIStyle.TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(userLbl, gbc);

        usernameField = UIStyle.createTextField();
        gbc.gridy = 1;
        formPanel.add(usernameField, gbc);

        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(UIStyle.FONT_BOLD);
        passLbl.setForeground(UIStyle.TEXT_DARK);
        gbc.gridy = 2;
        formPanel.add(passLbl, gbc);

        passwordField = UIStyle.createPasswordField();
        gbc.gridy = 3;
        formPanel.add(passwordField, gbc);

        JButton loginBtn = UIStyle.createButton("Sign In", UIStyle.TEAL);
        gbc.gridy = 4;
        gbc.insets = new Insets(16, 0, 4, 0);
        formPanel.add(loginBtn, gbc);

        JLabel hintLbl = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hintLbl.setFont(UIStyle.FONT_SMALL);
        hintLbl.setForeground(UIStyle.TEXT_MUTED);
        gbc.gridy = 5;
        gbc.insets = new Insets(6, 0, 0, 0);
        formPanel.add(hintLbl, gbc);

        loginBtn.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            if (authService.authenticate(username, password)) {
                dispose();
                new DashboardFrame(username).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password.",
                        "Authentication Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database connection failed: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

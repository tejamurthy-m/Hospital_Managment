package view;

import components.UIUtils;
import model.User;
import service.AuthService;
import service.UserSession;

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
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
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
 * Module 1: Login (existing users) & Sign Up (new users) with MySQL + SHA-256.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private final CardLayout authCardLayout = new CardLayout();
    private final JPanel rightCards = new JPanel(authCardLayout);

    // Login fields
    private final JTextField loginUserField = UIUtils.createStyledTextField(20);
    private final JPasswordField loginPassField = UIUtils.createStyledPasswordField(20);
    private final JLabel loginStatusLabel = new JLabel(" ");
    private JButton loginSubmitBtn;

    // Sign Up fields
    private final JTextField signupUserField = UIUtils.createStyledTextField(20);
    private final JPasswordField signupPassField = UIUtils.createStyledPasswordField(20);
    private final JPasswordField signupConfirmField = UIUtils.createStyledPasswordField(20);
    private final JLabel signupStatusLabel = new JLabel(" ");
    private JButton signupSubmitBtn;

    public LoginFrame() {
        setTitle("MediCare HMS - Login / Sign Up");
        setSize(900, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        add(createBrandPanel());

        rightCards.setBackground(Color.WHITE);
        rightCards.add(createLoginPanel(), "LOGIN");
        rightCards.add(createSignUpPanel(), "SIGNUP");
        add(rightCards);

        showLoginMode();
    }

    private JPanel createBrandPanel() {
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

        JLabel demoHint = new JLabel("Default Account: admin / admin123");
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
        return brandPanel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(32, 46, 32, 46));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel header = new JLabel("Login");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(UIUtils.TEXT_DARK);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(header, gbc);

        JLabel sub = new JLabel("Existing user? Enter your credentials");
        sub.setFont(UIUtils.FONT_REGULAR);
        sub.setForeground(UIUtils.TEXT_MUTED);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(sub, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(UIUtils.createFormLabel("USERNAME"), gbc);

        loginUserField.setPreferredSize(new Dimension(300, 40));
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(loginUserField, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(UIUtils.createFormLabel("PASSWORD"), gbc);

        loginPassField.setPreferredSize(new Dimension(300, 40));
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(loginPassField, gbc);

        JCheckBox showPass = createShowPasswordCheck(loginPassField);
        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(showPass, gbc);

        loginStatusLabel.setFont(UIUtils.FONT_SMALL);
        loginStatusLabel.setForeground(UIUtils.DANGER);
        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(loginStatusLabel, gbc);

        loginSubmitBtn = UIUtils.createPrimaryButton("Login");
        loginSubmitBtn.setPreferredSize(new Dimension(300, 42));
        loginSubmitBtn.addActionListener(e -> handleLogin());
        gbc.gridy = 8; gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(loginSubmitBtn, gbc);

        JButton switchBtn = createLinkButton("New user? Sign Up here");
        switchBtn.addActionListener(e -> showSignUpMode());
        gbc.gridy = 9; gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(switchBtn, gbc);

        return panel;
    }

    private JPanel createSignUpPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(26, 46, 26, 46));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel header = new JLabel("New User Sign Up");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(UIUtils.TEXT_DARK);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(header, gbc);

        JLabel sub = new JLabel("Create a new staff account");
        sub.setFont(UIUtils.FONT_REGULAR);
        sub.setForeground(UIUtils.TEXT_MUTED);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(sub, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(UIUtils.createFormLabel("USERNAME (MIN 3 CHARS)"), gbc);

        signupUserField.setPreferredSize(new Dimension(300, 38));
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(signupUserField, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(UIUtils.createFormLabel("PASSWORD (MIN 4 CHARS)"), gbc);

        signupPassField.setPreferredSize(new Dimension(300, 38));
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(signupPassField, gbc);

        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(UIUtils.createFormLabel("CONFIRM PASSWORD"), gbc);

        signupConfirmField.setPreferredSize(new Dimension(300, 38));
        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(signupConfirmField, gbc);

        JCheckBox showPass = createShowPasswordCheck(signupPassField, signupConfirmField);
        gbc.gridy = 8; gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(showPass, gbc);

        signupStatusLabel.setFont(UIUtils.FONT_SMALL);
        signupStatusLabel.setForeground(UIUtils.DANGER);
        gbc.gridy = 9; gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(signupStatusLabel, gbc);

        signupSubmitBtn = UIUtils.createNavyButton("Sign Up");
        signupSubmitBtn.setPreferredSize(new Dimension(300, 42));
        signupSubmitBtn.addActionListener(e -> handleSignUp());
        gbc.gridy = 10; gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(signupSubmitBtn, gbc);

        JButton switchBtn = createLinkButton("Already have an account? Login");
        switchBtn.addActionListener(e -> showLoginMode());
        gbc.gridy = 11; gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(switchBtn, gbc);

        return panel;
    }

    private JCheckBox createShowPasswordCheck(JPasswordField... fields) {
        JCheckBox check = new JCheckBox("Show password");
        check.setBackground(Color.WHITE);
        check.setFont(UIUtils.FONT_SMALL);
        check.setForeground(UIUtils.TEXT_MUTED);
        check.setFocusPainted(false);
        char defaultEcho = fields[0].getEchoChar();
        check.addActionListener(e -> {
            char echo = check.isSelected() ? (char) 0 : defaultEcho;
            for (JPasswordField f : fields) {
                f.setEchoChar(echo);
            }
        });
        return check;
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIUtils.FONT_BOLD);
        btn.setForeground(UIUtils.TEAL_DARK);
        btn.setBackground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showLoginMode() {
        loginStatusLabel.setText(" ");
        authCardLayout.show(rightCards, "LOGIN");
        getRootPane().setDefaultButton(loginSubmitBtn);
    }

    private void showSignUpMode() {
        signupStatusLabel.setText(" ");
        authCardLayout.show(rightCards, "SIGNUP");
        getRootPane().setDefaultButton(signupSubmitBtn);
    }

    private void handleLogin() {
        String username = loginUserField.getText();
        String password = new String(loginPassField.getPassword());

        try {
            User user = authService.authenticate(username, password);
            if (user != null) {
                UserSession.setCurrentUser(user);
                dispose();
                DashboardFrame dashboard = new DashboardFrame(user);
                dashboard.setVisible(true);
            } else {
                loginStatusLabel.setText("Invalid username or password.");
            }
        } catch (IllegalArgumentException ex) {
            loginStatusLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            loginStatusLabel.setText("Cannot connect to MySQL database.");
            UIUtils.showError(this,
                    "Unable to connect to MySQL database.\n"
                  + "Ensure MySQL is running and 'hospital_management' exists.\n\nDetails: " + ex.getMessage());
        }
    }

    private void handleSignUp() {
        String username = signupUserField.getText();
        String password = new String(signupPassField.getPassword());
        String confirm = new String(signupConfirmField.getPassword());

        try {
            User created = authService.register(username, password, confirm);
            signupUserField.setText("");
            signupPassField.setText("");
            signupConfirmField.setText("");
            UIUtils.showSuccess(this, "Account created for '" + created.getUsername() + "'! You can now login.");
            loginUserField.setText(created.getUsername());
            loginPassField.setText("");
            showLoginMode();
        } catch (IllegalArgumentException ex) {
            signupStatusLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            signupStatusLabel.setText("Cannot connect to MySQL database.");
            UIUtils.showError(this,
                    "Unable to create account in MySQL.\n\nDetails: " + ex.getMessage());
        }
    }
}

package view;

import components.UIUtils;
import model.User;
import service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

/**
 * Settings module for viewing user profile, database info, and changing password.
 */
public class SettingsPanel extends JPanel {

    private final AuthService authService = new AuthService();
    private final User currentUser;

    private final JPasswordField currentPassField = UIUtils.createStyledPasswordField(20);
    private final JPasswordField newPassField = UIUtils.createStyledPasswordField(20);
    private final JPasswordField confirmPassField = UIUtils.createStyledPasswordField(20);

    public SettingsPanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Settings & Account");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setOpaque(false);

        // Left Card: Profile & Database Info
        JPanel infoCard = UIUtils.createCardPanel();
        infoCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel profileTitle = new JLabel("Account & System Information");
        profileTitle.setFont(UIUtils.FONT_SUBTITLE);
        profileTitle.setForeground(UIUtils.TEXT_DARK);
        gbc.gridy = 0;
        infoCard.add(profileTitle, gbc);

        gbc.gridy = 1; infoCard.add(infoRow("Logged-in Username", currentUser.getUsername()), gbc);
        gbc.gridy = 2; infoCard.add(infoRow("User ID", "#" + currentUser.getUserId()), gbc);
        gbc.gridy = 3; infoCard.add(infoRow("Workspace Role", currentUser.isAdmin() ? "Administrator" : "Standard User"), gbc);
        gbc.gridy = 4; infoCard.add(infoRow("Database Server", "MySQL (localhost:3306 / hospital_management)"), gbc);
        gbc.gridy = 5; infoCard.add(infoRow("Password Hashing", "SHA-256"), gbc);

        // Right Card: Change Password
        JPanel passwordCard = UIUtils.createCardPanel();
        passwordCard.setLayout(new GridBagLayout());
        GridBagConstraints pgbc = new GridBagConstraints();
        pgbc.insets = new Insets(6, 6, 6, 6);
        pgbc.fill = GridBagConstraints.HORIZONTAL;
        pgbc.weightx = 1.0;
        pgbc.gridx = 0;

        JLabel passTitle = new JLabel("Change Password");
        passTitle.setFont(UIUtils.FONT_SUBTITLE);
        passTitle.setForeground(UIUtils.TEXT_DARK);
        pgbc.gridy = 0;
        passwordCard.add(passTitle, pgbc);

        pgbc.gridy = 1; passwordCard.add(UIUtils.createFormLabel("CURRENT PASSWORD *"), pgbc);
        pgbc.gridy = 2; passwordCard.add(currentPassField, pgbc);
        pgbc.gridy = 3; passwordCard.add(UIUtils.createFormLabel("NEW PASSWORD (MIN 4 CHARS) *"), pgbc);
        pgbc.gridy = 4; passwordCard.add(newPassField, pgbc);
        pgbc.gridy = 5; passwordCard.add(UIUtils.createFormLabel("CONFIRM NEW PASSWORD *"), pgbc);
        pgbc.gridy = 6; passwordCard.add(confirmPassField, pgbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        btnRow.setOpaque(false);
        JButton updatePassBtn = UIUtils.createPrimaryButton("Update Password");
        updatePassBtn.addActionListener(e -> handleChangePassword());
        btnRow.add(updatePassBtn);
        pgbc.gridy = 7;
        passwordCard.add(btnRow, pgbc);

        grid.add(infoCard);
        grid.add(passwordCard);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setOpaque(false);
        topWrapper.add(grid, BorderLayout.NORTH);
        add(topWrapper, BorderLayout.CENTER);
    }

    private JPanel infoRow(String label, String value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(UIUtils.createFormLabel(label.toUpperCase()));
        JLabel v = new JLabel(value);
        v.setFont(UIUtils.FONT_BOLD);
        v.setForeground(UIUtils.TEXT_DARK);
        p.add(v);
        return p;
    }

    private void handleChangePassword() {
        String current = new String(currentPassField.getPassword());
        String next = new String(newPassField.getPassword());
        String confirm = new String(confirmPassField.getPassword());

        try {
            if (authService.changePassword(currentUser, current, next, confirm)) {
                currentPassField.setText("");
                newPassField.setText("");
                confirmPassField.setText("");
                UIUtils.showSuccess(this, "Password updated successfully in MySQL.");
            }
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while updating password: " + ex.getMessage());
        }
    }
}

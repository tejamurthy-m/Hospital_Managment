package components;

import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Top Navigation Bar with Page Title, Breadcrumb, Date, Notifications, and User Profile.
 */
public class TopBar extends JPanel {

    private final JLabel pageTitleLabel = new JLabel("Dashboard");
    private final JLabel breadcrumbLabel = new JLabel("MediCare HMS  /  Dashboard");
    private final JButton notificationBtn;

    public TopBar(User currentUser, Runnable onNotificationClick) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 26, 12, 26)
        ));

        // Left: Page Title + Breadcrumb
        JPanel leftBox = new JPanel(new GridLayout(2, 1, 0, 2));
        leftBox.setOpaque(false);

        pageTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pageTitleLabel.setForeground(UIUtils.TEXT_DARK);

        breadcrumbLabel.setFont(UIUtils.FONT_SMALL);
        breadcrumbLabel.setForeground(UIUtils.TEXT_MUTED);

        leftBox.add(pageTitleLabel);
        leftBox.add(breadcrumbLabel);
        add(leftBox, BorderLayout.WEST);

        // Right: Date + Notification Indicator + User Profile Badge
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 2));
        rightBox.setOpaque(false);

        String formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel(formattedDate);
        dateLabel.setFont(UIUtils.FONT_SMALL);
        dateLabel.setForeground(UIUtils.TEXT_MUTED);

        notificationBtn = new JButton("Notifications (0)") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIUtils.BG_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        notificationBtn.setFont(UIUtils.FONT_BOLD);
        notificationBtn.setForeground(UIUtils.NAVY);
        notificationBtn.setFocusPainted(false);
        notificationBtn.setBorderPainted(false);
        notificationBtn.setContentAreaFilled(false);
        notificationBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        notificationBtn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        notificationBtn.addActionListener(e -> onNotificationClick.run());

        JPanel profileBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIUtils.TEAL_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        profileBadge.setOpaque(false);
        profileBadge.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));

        String roleText = currentUser.isAdmin() ? "Admin" : "User";
        JLabel userLabel = new JLabel(currentUser.getUsername() + "  [" + roleText + "]");
        userLabel.setFont(UIUtils.FONT_BOLD);
        userLabel.setForeground(UIUtils.TEAL_DARK);
        profileBadge.add(userLabel);

        rightBox.add(dateLabel);
        rightBox.add(notificationBtn);
        rightBox.add(profileBadge);
        add(rightBox, BorderLayout.EAST);
    }

    public void setPageInfo(String title) {
        pageTitleLabel.setText(title);
        breadcrumbLabel.setText("MediCare HMS  /  " + title);
    }

    public void setNotificationCount(int count) {
        notificationBtn.setText("Notifications (" + count + ")");
        notificationBtn.setForeground(count > 0 ? UIUtils.TEAL_DARK : UIUtils.TEXT_MUTED);
    }
}

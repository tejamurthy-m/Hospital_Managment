package components;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Reusable Navy Blue Sidebar with module navigation and logout button.
 */
public class Sidebar extends JPanel {

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeKey = "DASHBOARD";

    public Sidebar(Consumer<String> onNavigate, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(UIUtils.NAVY);
        setPreferredSize(new Dimension(230, 0));

        // Brand Header
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        brandPanel.setBackground(UIUtils.NAVY);
        brandPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 65, 105)),
                BorderFactory.createEmptyBorder(22, 20, 18, 20)
        ));

        JLabel appTitle = new JLabel("MediCare HMS");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);

        JLabel appSubtitle = new JLabel("Hospital Administration");
        appSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSubtitle.setForeground(new Color(148, 163, 184));

        brandPanel.add(appTitle);
        brandPanel.add(appSubtitle);
        add(brandPanel, BorderLayout.NORTH);

        // Navigation Menu
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(UIUtils.NAVY);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        addNavButton(menuPanel, "DASHBOARD", "Dashboard", onNavigate);
        addNavButton(menuPanel, "PATIENTS", "Patient Management", onNavigate);
        addNavButton(menuPanel, "DOCTORS", "Doctor Management", onNavigate);
        addNavButton(menuPanel, "APPOINTMENTS", "Appointments", onNavigate);
        addNavButton(menuPanel, "BILLING", "Billing & Receipts", onNavigate);

        add(menuPanel, BorderLayout.CENTER);

        // Logout Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(UIUtils.NAVY);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 18, 12));

        JButton logoutBtn = UIUtils.createDangerButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());
        footerPanel.add(logoutBtn, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        setActive("DASHBOARD");
    }

    private void addNavButton(JPanel container, String key, String label, Consumer<String> onNavigate) {
        JButton btn = new JButton(label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(UIUtils.NAVY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(206, 44));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        btn.addActionListener(e -> {
            setActive(key);
            onNavigate.accept(key);
        });

        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    public void setActive(String key) {
        this.activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(activeKey)) {
                btn.setBackground(UIUtils.TEAL);
            } else {
                btn.setBackground(UIUtils.NAVY);
            }
        }
    }
}

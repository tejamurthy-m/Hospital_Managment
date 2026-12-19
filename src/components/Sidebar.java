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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Modern Navy Sidebar with role-aware navigation and rounded active pill.
 */
public class Sidebar extends JPanel {

    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private String activeKey = "DASHBOARD";

    public Sidebar(boolean isAdmin, Consumer<String> onNavigate, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(UIUtils.NAVY);
        setPreferredSize(new Dimension(240, 0));

        // Brand Header
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        brandPanel.setBackground(UIUtils.NAVY);
        brandPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)),
                BorderFactory.createEmptyBorder(24, 22, 20, 22)
        ));

        JLabel appTitle = new JLabel("MediCare HMS");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        appTitle.setForeground(Color.WHITE);

        JLabel appSubtitle = new JLabel(isAdmin ? "Admin & Staff Portal" : "Personal Workspace");
        appSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSubtitle.setForeground(new Color(94, 234, 212));

        brandPanel.add(appTitle);
        brandPanel.add(appSubtitle);
        add(brandPanel, BorderLayout.NORTH);

        // Navigation Menu
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(UIUtils.NAVY);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        addNavButton(menuPanel, "DASHBOARD", "Dashboard", onNavigate);
        addNavButton(menuPanel, "PATIENTS", "Patients", onNavigate);
        addNavButton(menuPanel, "DOCTORS", "Doctors", onNavigate);
        addNavButton(menuPanel, "APPOINTMENTS", "Appointments", onNavigate);
        addNavButton(menuPanel, "BILLING", "Billing & Receipts", onNavigate);
        addNavButton(menuPanel, "REPORTS", "Reports & Analytics", onNavigate);
        addNavButton(menuPanel, "SETTINGS", "Settings", onNavigate);

        add(menuPanel, BorderLayout.CENTER);

        // Logout Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(UIUtils.NAVY);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 20, 14));

        JButton logoutBtn = UIUtils.createDangerButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());
        footerPanel.add(logoutBtn, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        setActive("DASHBOARD");
    }

    private void addNavButton(JPanel container, String key, String label, Consumer<String> onNavigate) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> {
            setActive(key);
            onNavigate.accept(key);
        });
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(8));
    }

    public void setActive(String key) {
        this.activeKey = key;
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(activeKey));
        }
    }

    private static class NavButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;

        NavButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(new Color(203, 213, 225));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(212, 44));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? UIUtils.TEAL : UIUtils.NAVY_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}

package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Reusable Navy Blue sidebar navigation panel.
 */
public class Sidebar extends JPanel {

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public Sidebar(Consumer<String> onNavigate, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(UIStyle.NAVY);
        setPreferredSize(new Dimension(225, 0));

        // Top Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBackground(UIStyle.NAVY);
        brandPanel.setBorder(new EmptyBorder(24, 20, 24, 20));

        JLabel title = new JLabel("CITY CARE");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UIStyle.WHITE);

        JLabel subtitle = new JLabel("Hospital Management");
        subtitle.setFont(UIStyle.FONT_SMALL);
        subtitle.setForeground(new Color(176, 190, 210));

        brandPanel.add(title);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(subtitle);

        // Center Navigation Buttons
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(0, 1, 0, 6));
        menuPanel.setBackground(UIStyle.NAVY);
        menuPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        String[] items = {"Dashboard", "Patients", "Doctors", "Appointments", "Billing"};
        for (String item : items) {
            JButton btn = new JButton(item);
            btn.setFont(UIStyle.FONT_BOLD);
            btn.setForeground(UIStyle.WHITE);
            btn.setBackground(UIStyle.NAVY);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(12, 16, 12, 16));
            btn.addActionListener(e -> {
                setActive(item);
                onNavigate.accept(item);
            });
            navButtons.put(item, btn);
            menuPanel.add(btn);
        }

        // Bottom Logout Button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(UIStyle.NAVY);
        bottomPanel.setBorder(new EmptyBorder(16, 12, 20, 12));

        JButton logoutBtn = UIStyle.createButton("Logout", UIStyle.DANGER);
        logoutBtn.addActionListener(e -> onLogout.run());
        bottomPanel.add(logoutBtn, BorderLayout.CENTER);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(UIStyle.NAVY);
        topWrapper.add(brandPanel, BorderLayout.NORTH);
        topWrapper.add(menuPanel, BorderLayout.CENTER);

        add(topWrapper, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.SOUTH);

        setActive("Dashboard");
    }

    public void setActive(String activeKey) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(activeKey)) {
                btn.setBackground(UIStyle.TEAL);
            } else {
                btn.setBackground(UIStyle.NAVY);
            }
        }
    }
}

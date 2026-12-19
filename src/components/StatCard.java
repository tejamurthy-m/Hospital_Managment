package components;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Reusable KPI Statistic Card for the Dashboard.
 */
public class StatCard extends JPanel {

    private final JLabel valueLabel;

    public StatCard(String title, String initialValue, Color accentColor) {
        setLayout(new BorderLayout(12, 0));
        setBackground(UIUtils.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        setPreferredSize(new Dimension(210, 105));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(5, 0));
        add(accentBar, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIUtils.FONT_BOLD);
        titleLabel.setForeground(UIUtils.TEXT_MUTED);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(UIUtils.TEXT_DARK);

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        add(textPanel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}

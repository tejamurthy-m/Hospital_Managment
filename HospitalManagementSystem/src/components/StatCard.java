package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * Reusable metric card component used on the Dashboard.
 */
public class StatCard extends JPanel {

    private final JLabel valueLabel;

    public StatCard(String title, String initialValue, Color accentColor) {
        setLayout(new BorderLayout(0, 8));
        setBackground(UIStyle.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(4, 0, 0, 0, accentColor),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIStyle.FONT_SMALL);
        titleLabel.setForeground(UIStyle.TEXT_MUTED);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(UIStyle.TEXT_DARK);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}

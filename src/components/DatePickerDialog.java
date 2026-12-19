package components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Pure Java Swing Calendar Date Picker Dialog (no external dependencies).
 */
public class DatePickerDialog extends JDialog {

    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel daysGrid = new JPanel(new GridLayout(0, 7, 6, 6));

    public DatePickerDialog(Window owner, LocalDate initialDate) {
        super(owner, "Select Date", ModalityType.APPLICATION_MODAL);
        this.selectedDate = initialDate != null ? initialDate : LocalDate.now();
        this.currentMonth = YearMonth.from(this.selectedDate);

        setSize(390, 360);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(Color.WHITE);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Month Navigation Header
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBackground(Color.WHITE);

        JButton prevBtn = createNavBtn("<");
        JButton nextBtn = createNavBtn(">");
        prevBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            renderCalendar();
        });
        nextBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            renderCalendar();
        });

        monthLabel.setFont(UIUtils.FONT_SUBTITLE);
        monthLabel.setForeground(UIUtils.TEXT_DARK);

        header.add(prevBtn, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Calendar Grid
        daysGrid.setBackground(Color.WHITE);
        add(daysGrid, BorderLayout.CENTER);

        // Today Shortcut
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        JButton todayBtn = UIUtils.createSecondaryButton("Today (" + LocalDate.now() + ")");
        todayBtn.addActionListener(e -> {
            selectedDate = LocalDate.now();
            dispose();
        });
        footer.add(todayBtn, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        renderCalendar();
    }

    private JButton createNavBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIUtils.FONT_BOLD);
        btn.setForeground(UIUtils.TEXT_DARK);
        btn.setBackground(UIUtils.BG_LIGHT);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void renderCalendar() {
        daysGrid.removeAll();
        String monthTitle = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + currentMonth.getYear();
        monthLabel.setText(monthTitle);

        String[] weekdays = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : weekdays) {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(UIUtils.TEXT_MUTED);
            daysGrid.add(lbl);
        }

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int startOffset = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday = 0
        for (int i = 0; i < startOffset; i++) {
            daysGrid.add(new JLabel(""));
        }

        LocalDate today = LocalDate.now();
        int daysInMonth = currentMonth.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFont(UIUtils.FONT_BOLD);
            dayBtn.setOpaque(true);
            dayBtn.setContentAreaFilled(true);
            dayBtn.setFocusPainted(false);
            dayBtn.setBorderPainted(false);
            dayBtn.setMargin(new Insets(0, 0, 0, 0));
            dayBtn.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
            dayBtn.setHorizontalAlignment(SwingConstants.CENTER);
            dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayBtn.setPreferredSize(new Dimension(42, 34));

            if (date.equals(selectedDate)) {
                dayBtn.setBackground(UIUtils.TEAL);
                dayBtn.setForeground(Color.WHITE);
            } else if (date.equals(today)) {
                dayBtn.setBackground(UIUtils.TEAL_SOFT);
                dayBtn.setForeground(UIUtils.TEAL_DARK);
            } else {
                dayBtn.setBackground(UIUtils.BG_LIGHT);
                dayBtn.setForeground(UIUtils.TEXT_DARK);
            }

            dayBtn.addActionListener(e -> {
                selectedDate = date;
                dispose();
            });
            daysGrid.add(dayBtn);
        }

        daysGrid.revalidate();
        daysGrid.repaint();
    }

    public static LocalDate pickDate(Window owner, LocalDate initialDate) {
        DatePickerDialog dialog = new DatePickerDialog(owner, initialDate);
        dialog.setVisible(true);
        return dialog.selectedDate;
    }
}

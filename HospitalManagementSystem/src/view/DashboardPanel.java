package view;

import components.StatCard;
import components.UIStyle;
import dao.AppointmentDAO;
import dao.BillDAO;
import dao.DoctorDAO;
import dao.PatientDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Module 2: Dashboard Overview displaying live MySQL statistics and quick navigation.
 */
public class DashboardPanel extends JPanel {

    private final StatCard patientsCard;
    private final StatCard doctorsCard;
    private final StatCard appointmentsCard;
    private final StatCard completedCard;
    private final StatCard revenueCard;

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();

    public DashboardPanel(String username, Consumer<String> onNavigate) {
        setLayout(new BorderLayout(0, 20));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header Row
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UIStyle.BG_LIGHT);

        JLabel welcomeLabel = new JLabel("Welcome back, " + username);
        welcomeLabel.setFont(UIStyle.FONT_TITLE);
        welcomeLabel.setForeground(UIStyle.TEXT_DARK);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel("Today: " + today);
        dateLabel.setFont(UIStyle.FONT_BODY);
        dateLabel.setForeground(UIStyle.TEXT_MUTED);

        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(dateLabel, BorderLayout.EAST);

        // Statistics Cards Grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 16, 16));
        statsGrid.setBackground(UIStyle.BG_LIGHT);

        patientsCard = new StatCard("Total Patients", "0", UIStyle.TEAL);
        doctorsCard = new StatCard("Total Doctors", "0", UIStyle.LIGHT_BLUE);
        appointmentsCard = new StatCard("Total Appointments", "0", new Color(106, 27, 154));
        completedCard = new StatCard("Completed Appts", "0", new Color(46, 125, 50));
        revenueCard = new StatCard("Total Revenue", "Rs. 0.00", new Color(245, 124, 0));

        statsGrid.add(patientsCard);
        statsGrid.add(doctorsCard);
        statsGrid.add(appointmentsCard);
        statsGrid.add(completedCard);
        statsGrid.add(revenueCard);

        // Quick Navigation Cards
        JPanel quickSection = UIStyle.createCardPanel();
        quickSection.setLayout(new BorderLayout(0, 14));

        JLabel quickTitle = new JLabel("Quick Navigation");
        quickTitle.setFont(UIStyle.FONT_SUBTITLE);
        quickTitle.setForeground(UIStyle.TEXT_DARK);

        JPanel quickButtons = new JPanel(new GridLayout(2, 2, 16, 16));
        quickButtons.setBackground(UIStyle.WHITE);

        quickButtons.add(createQuickCard("Manage Patients", "Register, update, or search patient records", "Patients", UIStyle.TEAL, onNavigate));
        quickButtons.add(createQuickCard("Manage Doctors", "Add doctors, specializations, and fees", "Doctors", UIStyle.LIGHT_BLUE, onNavigate));
        quickButtons.add(createQuickCard("Appointments", "Book, update, or cancel appointments", "Appointments", UIStyle.NAVY, onNavigate));
        quickButtons.add(createQuickCard("Billing & Receipts", "Generate bills and print summaries", "Billing", new Color(46, 125, 50), onNavigate));

        quickSection.add(quickTitle, BorderLayout.NORTH);
        quickSection.add(quickButtons, BorderLayout.CENTER);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 20));
        centerWrapper.setBackground(UIStyle.BG_LIGHT);
        centerWrapper.add(statsGrid, BorderLayout.NORTH);
        centerWrapper.add(quickSection, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private JButton createQuickCard(String title, String desc, String target, Color accent, Consumer<String> onNavigate) {
        JButton btn = new JButton("<html><b>" + title + "</b><br><span style='font-weight:normal;font-size:11px;'>" + desc + "</span></html>");
        btn.setFont(UIStyle.FONT_BODY);
        btn.setBackground(UIStyle.BG_LIGHT);
        btn.setForeground(UIStyle.TEXT_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                new EmptyBorder(18, 18, 18, 18)
        ));
        btn.addActionListener(e -> onNavigate.accept(target));
        return btn;
    }

    public void refreshStats() {
        try {
            patientsCard.setValue(String.valueOf(patientDAO.getPatientCount()));
            doctorsCard.setValue(String.valueOf(doctorDAO.getDoctorCount()));
            appointmentsCard.setValue(String.valueOf(appointmentDAO.getAppointmentCount()));
            completedCard.setValue(String.valueOf(appointmentDAO.getCompletedAppointmentCount()));
            revenueCard.setValue(String.format("Rs. %.2f", billDAO.getTotalRevenue()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load dashboard stats: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package view;

import components.StatCard;
import components.UIUtils;
import dao.AppointmentDAO;
import dao.BillDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Module 2: Dashboard Home showing live MySQL KPIs, current date, and quick navigation.
 */
public class DashboardHomePanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();

    private final StatCard totalPatientsCard;
    private final StatCard totalDoctorsCard;
    private final StatCard totalAppointmentsCard;
    private final StatCard completedAppointmentsCard;
    private final StatCard totalRevenueCard;

    public DashboardHomePanel(User currentUser, Consumer<String> onNavigate) {
        setLayout(new BorderLayout(0, 20));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Top Welcome Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel welcomeBox = new JPanel(new GridLayout(2, 1, 0, 4));
        welcomeBox.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome back, " + currentUser.getUsername() + "!");
        welcomeLabel.setFont(UIUtils.FONT_TITLE);
        welcomeLabel.setForeground(UIUtils.TEXT_DARK);

        JLabel subLabel = new JLabel("Here is today's live overview of hospital operations.");
        subLabel.setFont(UIUtils.FONT_REGULAR);
        subLabel.setForeground(UIUtils.TEXT_MUTED);

        welcomeBox.add(welcomeLabel);
        welcomeBox.add(subLabel);
        headerPanel.add(welcomeBox, BorderLayout.WEST);

        String formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel(formattedDate);
        dateLabel.setFont(UIUtils.FONT_BOLD);
        dateLabel.setForeground(UIUtils.NAVY);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Content: KPI Cards + Quick Navigation Cards
        JPanel centerPanel = new JPanel(new BorderLayout(0, 24));
        centerPanel.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        statsGrid.setOpaque(false);

        totalPatientsCard = new StatCard("Total Patients", "0", UIUtils.TEAL);
        totalDoctorsCard = new StatCard("Total Doctors", "0", new Color(14, 165, 233));
        totalAppointmentsCard = new StatCard("Total Appointments", "0", new Color(99, 102, 241));
        completedAppointmentsCard = new StatCard("Completed Appointments", "0", new Color(22, 163, 74));
        totalRevenueCard = new StatCard("Total Billing Revenue", "Rs. 0.00", new Color(234, 88, 12));

        statsGrid.add(totalPatientsCard);
        statsGrid.add(totalDoctorsCard);
        statsGrid.add(totalAppointmentsCard);
        statsGrid.add(completedAppointmentsCard);
        statsGrid.add(totalRevenueCard);

        JPanel refreshCard = UIUtils.createCardPanel();
        refreshCard.setLayout(new BorderLayout(0, 8));
        JLabel syncTitle = new JLabel("Live MySQL Sync");
        syncTitle.setFont(UIUtils.FONT_SUBTITLE);
        syncTitle.setForeground(UIUtils.TEXT_DARK);
        JButton refreshBtn = UIUtils.createNavyButton("Refresh Statistics");
        refreshBtn.addActionListener(e -> refreshData());
        refreshCard.add(syncTitle, BorderLayout.NORTH);
        refreshCard.add(refreshBtn, BorderLayout.SOUTH);
        statsGrid.add(refreshCard);

        centerPanel.add(statsGrid, BorderLayout.NORTH);

        // Quick Navigation Section
        JPanel quickNavSection = new JPanel(new BorderLayout(0, 12));
        quickNavSection.setOpaque(false);

        JLabel quickTitle = new JLabel("Quick Actions");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        quickTitle.setForeground(UIUtils.TEXT_DARK);
        quickNavSection.add(quickTitle, BorderLayout.NORTH);

        JPanel quickGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        quickGrid.setOpaque(false);
        quickGrid.add(createQuickCard("Register Patient", "Add or search patient records", "Open Patients",
                () -> onNavigate.accept("PATIENTS")));
        quickGrid.add(createQuickCard("Manage Doctors", "Add doctors & consultation fees", "Open Doctors",
                () -> onNavigate.accept("DOCTORS")));
        quickGrid.add(createQuickCard("Book Appointment", "Schedule or update visits", "Open Appointments",
                () -> onNavigate.accept("APPOINTMENTS")));
        quickGrid.add(createQuickCard("Generate Bill", "Create & print patient receipts", "Open Billing",
                () -> onNavigate.accept("BILLING")));

        quickNavSection.add(quickGrid, BorderLayout.CENTER);
        centerPanel.add(quickNavSection, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createQuickCard(String title, String description, String btnText, Runnable action) {
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UIUtils.FONT_SUBTITLE);
        t.setForeground(UIUtils.TEXT_DARK);
        JLabel d = new JLabel("<html>" + description + "</html>");
        d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        d.setForeground(UIUtils.TEXT_MUTED);
        text.add(t);
        text.add(d);

        JButton btn = UIUtils.createPrimaryButton(btnText);
        btn.addActionListener(e -> action.run());

        card.add(text, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        try {
            totalPatientsCard.setValue(String.valueOf(patientDAO.getTotalPatients()));
            totalDoctorsCard.setValue(String.valueOf(doctorDAO.getTotalDoctors()));
            totalAppointmentsCard.setValue(String.valueOf(appointmentDAO.getTotalAppointments()));
            completedAppointmentsCard.setValue(String.valueOf(appointmentDAO.getCompletedAppointments()));
            totalRevenueCard.setValue(String.format("Rs. %.2f", billDAO.getTotalRevenue()));
        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load dashboard statistics: " + ex.getMessage());
        }
    }
}

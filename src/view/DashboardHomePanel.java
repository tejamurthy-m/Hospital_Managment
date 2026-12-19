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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Module 2: Role-aware Dashboard Home (Admin Dashboard vs. New User Portal).
 */
public class DashboardHomePanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();

    private final boolean isAdmin;

    private StatCard totalPatientsCard;
    private StatCard totalDoctorsCard;
    private StatCard totalAppointmentsCard;
    private StatCard completedAppointmentsCard;
    private StatCard totalRevenueCard;

    public DashboardHomePanel(User currentUser, Consumer<String> onNavigate) {
        this.isAdmin = currentUser.isAdmin();

        setLayout(new BorderLayout(0, 22));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        // Top Welcome Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel welcomeBox = new JPanel(new GridLayout(2, 1, 0, 4));
        welcomeBox.setOpaque(false);

        JLabel welcomeLabel = new JLabel(isAdmin
                ? "Welcome back, " + currentUser.getUsername() + " (Admin)"
                : "Welcome, " + currentUser.getUsername() + " (Personal Workspace)");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(UIUtils.TEXT_DARK);

        JLabel subLabel = new JLabel(isAdmin
                ? "Live hospital administration overview powered by MySQL"
                : "Your private workspace — add your own patients, doctors, appointments & bills");
        subLabel.setFont(UIUtils.FONT_REGULAR);
        subLabel.setForeground(UIUtils.TEXT_MUTED);

        welcomeBox.add(welcomeLabel);
        welcomeBox.add(subLabel);
        headerPanel.add(welcomeBox, BorderLayout.WEST);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightHeader.setOpaque(false);

        String formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel(formattedDate);
        dateLabel.setFont(UIUtils.FONT_BOLD);
        dateLabel.setForeground(UIUtils.TEXT_MUTED);

        JButton refreshBtn = UIUtils.createNavyButton("Refresh");
        refreshBtn.addActionListener(e -> refreshData());

        rightHeader.add(dateLabel);
        rightHeader.add(refreshBtn);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(0, 26));
        centerPanel.setOpaque(false);

        if (isAdmin) {
            centerPanel.add(buildAdminStats(), BorderLayout.NORTH);
            centerPanel.add(buildAdminQuickActions(onNavigate), BorderLayout.CENTER);
        } else {
            centerPanel.add(buildAdminStats(), BorderLayout.NORTH);
            centerPanel.add(buildUserQuickActions(onNavigate), BorderLayout.CENTER);
        }

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildAdminStats() {
        JPanel statsContainer = new JPanel(new GridLayout(2, 1, 0, 16));
        statsContainer.setOpaque(false);

        JPanel topStatsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        topStatsRow.setOpaque(false);
        totalPatientsCard = new StatCard("Total Patients", "0", UIUtils.TEAL);
        totalDoctorsCard = new StatCard("Total Doctors", "0", new Color(14, 165, 233));
        totalAppointmentsCard = new StatCard("Total Appointments", "0", new Color(99, 102, 241));
        topStatsRow.add(totalPatientsCard);
        topStatsRow.add(totalDoctorsCard);
        topStatsRow.add(totalAppointmentsCard);

        JPanel bottomStatsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomStatsRow.setOpaque(false);
        completedAppointmentsCard = new StatCard("Completed Appointments", "0", new Color(22, 163, 74));
        totalRevenueCard = new StatCard("Total Billing Revenue", "Rs. 0.00", new Color(234, 88, 12));
        bottomStatsRow.add(completedAppointmentsCard);
        bottomStatsRow.add(totalRevenueCard);

        statsContainer.add(topStatsRow);
        statsContainer.add(bottomStatsRow);
        return statsContainer;
    }

    private JPanel buildUserStats() {
        JPanel userStatsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        userStatsRow.setOpaque(false);

        totalDoctorsCard = new StatCard("Available Doctors", "0", new Color(14, 165, 233));
        totalAppointmentsCard = new StatCard("Total Appointments", "0", new Color(99, 102, 241));
        completedAppointmentsCard = new StatCard("Completed Visits", "0", new Color(22, 163, 74));

        userStatsRow.add(totalDoctorsCard);
        userStatsRow.add(totalAppointmentsCard);
        userStatsRow.add(completedAppointmentsCard);
        return userStatsRow;
    }

    private JPanel buildAdminQuickActions(Consumer<String> onNavigate) {
        JPanel quickNavSection = new JPanel(new BorderLayout(0, 12));
        quickNavSection.setOpaque(false);

        JLabel quickTitle = new JLabel("Administration Quick Actions");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        quickTitle.setForeground(UIUtils.TEXT_DARK);
        quickNavSection.add(quickTitle, BorderLayout.NORTH);

        JPanel quickGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        quickGrid.setOpaque(false);
        quickGrid.add(createQuickCard("Patients", "Register, update, or search patient records", "Open Patients",
                () -> onNavigate.accept("PATIENTS")));
        quickGrid.add(createQuickCard("Doctors", "Manage doctor profiles and fees", "Open Doctors",
                () -> onNavigate.accept("DOCTORS")));
        quickGrid.add(createQuickCard("Appointments", "Schedule, complete, or cancel visits", "Open Appointments",
                () -> onNavigate.accept("APPOINTMENTS")));
        quickGrid.add(createQuickCard("Billing", "Generate invoices and print receipts", "Open Billing",
                () -> onNavigate.accept("BILLING")));

        quickNavSection.add(quickGrid, BorderLayout.CENTER);
        return quickNavSection;
    }

    private JPanel buildUserQuickActions(Consumer<String> onNavigate) {
        JPanel quickNavSection = new JPanel(new BorderLayout(0, 12));
        quickNavSection.setOpaque(false);

        JLabel quickTitle = new JLabel("Get Started");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        quickTitle.setForeground(UIUtils.TEXT_DARK);
        quickNavSection.add(quickTitle, BorderLayout.NORTH);

        JPanel quickGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        quickGrid.setOpaque(false);
        quickGrid.add(createQuickCard("Add Patients", "Register your new patients", "Open Patients",
                () -> onNavigate.accept("PATIENTS")));
        quickGrid.add(createQuickCard("Add Doctors", "Add doctors and consultation fees", "Open Doctors",
                () -> onNavigate.accept("DOCTORS")));
        quickGrid.add(createQuickCard("Book Appointment", "Pick a doctor, calendar date & time", "Book Now",
                () -> onNavigate.accept("APPOINTMENTS")));
        quickGrid.add(createQuickCard("Bills & Receipts", "Generate and print your receipts", "Open Billing",
                () -> onNavigate.accept("BILLING")));

        quickNavSection.add(quickGrid, BorderLayout.CENTER);
        return quickNavSection;
    }

    private JPanel createQuickCard(String title, String description, String btnText, Runnable action) {
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 6));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UIUtils.FONT_SUBTITLE);
        t.setForeground(UIUtils.TEXT_DARK);
        JLabel d = new JLabel("<html>" + description + "</html>");
        d.setFont(UIUtils.FONT_SMALL);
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

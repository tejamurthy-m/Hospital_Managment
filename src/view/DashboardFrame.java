package view;

import components.NotificationDialog;
import components.Sidebar;
import components.TopBar;
import components.UIUtils;
import dao.AppointmentDAO;
import dao.PatientDAO;
import model.User;
import service.UserSession;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.sql.SQLException;

/**
 * Main Application Frame containing Sidebar, TopBar, and CardLayout module panels.
 */
public class DashboardFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Sidebar sidebar;
    private final TopBar topBar;

    private final DashboardHomePanel homePanel;
    private final PatientPanel patientPanel;
    private final DoctorPanel doctorPanel;
    private final AppointmentPanel appointmentPanel;
    private final BillingPanel billingPanel;
    private final ReportsPanel reportsPanel;
    private final SettingsPanel settingsPanel;

    public DashboardFrame(User currentUser) {
        boolean isAdmin = currentUser.isAdmin();

        setTitle(isAdmin
                ? "MediCare HMS - Administration Dashboard"
                : "MediCare HMS - " + currentUser.getUsername() + "'s Workspace");
        setSize(1280, 780);
        setMinimumSize(new java.awt.Dimension(1060, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        sidebar = new Sidebar(isAdmin, this::navigateTo, this::handleLogout);
        add(sidebar, BorderLayout.WEST);

        topBar = new TopBar(currentUser, () -> new NotificationDialog(this).setVisible(true));

        homePanel = new DashboardHomePanel(currentUser, this::navigateTo);
        patientPanel = new PatientPanel();
        doctorPanel = new DoctorPanel(false);
        appointmentPanel = new AppointmentPanel();
        billingPanel = new BillingPanel();
        reportsPanel = new ReportsPanel();
        settingsPanel = new SettingsPanel(currentUser);

        contentPanel.add(homePanel, "DASHBOARD");
        contentPanel.add(patientPanel, "PATIENTS");
        contentPanel.add(doctorPanel, "DOCTORS");
        contentPanel.add(appointmentPanel, "APPOINTMENTS");
        contentPanel.add(billingPanel, "BILLING");
        contentPanel.add(reportsPanel, "REPORTS");
        contentPanel.add(settingsPanel, "SETTINGS");

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.add(topBar, BorderLayout.NORTH);
        rightWrapper.add(contentPanel, BorderLayout.CENTER);

        add(rightWrapper, BorderLayout.CENTER);
        navigateTo("DASHBOARD");
    }

    public void navigateTo(String moduleKey) {
        sidebar.setActive(moduleKey);
        switch (moduleKey) {
            case "DASHBOARD":
                topBar.setPageInfo("Dashboard");
                homePanel.refreshData();
                break;
            case "PATIENTS":
                topBar.setPageInfo("Patient Management");
                patientPanel.refreshData();
                break;
            case "DOCTORS":
                topBar.setPageInfo("Doctor Management");
                doctorPanel.refreshData();
                break;
            case "APPOINTMENTS":
                topBar.setPageInfo("Appointment Management");
                appointmentPanel.refreshData();
                break;
            case "BILLING":
                topBar.setPageInfo("Billing & Receipts");
                billingPanel.refreshData();
                break;
            case "REPORTS":
                topBar.setPageInfo("Reports & Analytics");
                reportsPanel.refreshData();
                break;
            case "SETTINGS":
                topBar.setPageInfo("Settings");
                break;
            default:
                break;
        }
        refreshNotificationBadge();
        cardLayout.show(contentPanel, moduleKey);
    }

    private void refreshNotificationBadge() {
        try {
            AppointmentDAO apptDAO = new AppointmentDAO();
            int upcoming = apptDAO.getUpcomingAppointmentsCount();
            int cancelled = apptDAO.getCancelledAppointments();
            int recentPatients = new PatientDAO().getRecentPatients(5).size();
            topBar.setNotificationCount(upcoming + cancelled + recentPatients);
        } catch (SQLException ignored) {
            topBar.setNotificationCount(0);
        }
    }

    private void handleLogout() {
        if (UIUtils.confirm(this, "Are you sure you want to logout?")) {
            UserSession.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}

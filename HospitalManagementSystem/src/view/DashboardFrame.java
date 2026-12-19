package view;

import components.Sidebar;
import components.UIStyle;

import javax.swing.*;
import java.awt.*;

/**
 * Main application frame hosting the Sidebar and CardLayout module panels.
 */
public class DashboardFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Sidebar sidebar;

    private final DashboardPanel dashboardPanel;
    private final PatientPanel patientPanel;
    private final DoctorPanel doctorPanel;
    private final AppointmentPanel appointmentPanel;
    private final BillingPanel billingPanel;

    public DashboardFrame(String username) {
        setTitle("Hospital Management System - City Care Hospital");
        setSize(1200, 740);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        dashboardPanel = new DashboardPanel(username, this::navigateTo);
        patientPanel = new PatientPanel();
        doctorPanel = new DoctorPanel();
        appointmentPanel = new AppointmentPanel();
        billingPanel = new BillingPanel();

        contentPanel.setBackground(UIStyle.BG_LIGHT);
        contentPanel.add(dashboardPanel, "Dashboard");
        contentPanel.add(patientPanel, "Patients");
        contentPanel.add(doctorPanel, "Doctors");
        contentPanel.add(appointmentPanel, "Appointments");
        contentPanel.add(billingPanel, "Billing");

        sidebar = new Sidebar(this::navigateTo, this::handleLogout);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        navigateTo("Dashboard");
    }

    public void navigateTo(String page) {
        sidebar.setActive(page);
        switch (page) {
            case "Dashboard":
                dashboardPanel.refreshStats();
                break;
            case "Patients":
                patientPanel.refreshTable();
                break;
            case "Doctors":
                doctorPanel.refreshTable();
                break;
            case "Appointments":
                appointmentPanel.refreshData();
                break;
            case "Billing":
                billingPanel.refreshData();
                break;
            default:
                break;
        }
        cardLayout.show(contentPanel, page);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}

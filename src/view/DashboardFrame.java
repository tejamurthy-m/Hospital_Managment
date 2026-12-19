package view;

import components.Sidebar;
import components.UIUtils;
import model.User;
import service.UserSession;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;

/**
 * Main Application Frame containing role-aware Sidebar and CardLayout module panels.
 */
public class DashboardFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Sidebar sidebar;

    private final DashboardHomePanel homePanel;
    private final PatientPanel patientPanel;
    private final DoctorPanel doctorPanel;
    private final AppointmentPanel appointmentPanel;
    private final BillingPanel billingPanel;

    public DashboardFrame(User currentUser) {
        boolean isAdmin = currentUser.isAdmin();

        setTitle(isAdmin
                ? "MediCare HMS - Administration Dashboard"
                : "MediCare HMS - " + currentUser.getUsername() + "'s Workspace");
        setSize(1220, 740);
        setMinimumSize(new java.awt.Dimension(1020, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        sidebar = new Sidebar(isAdmin, this::navigateTo, this::handleLogout);
        add(sidebar, BorderLayout.WEST);

        homePanel = new DashboardHomePanel(currentUser, this::navigateTo);
        patientPanel = new PatientPanel();
        doctorPanel = new DoctorPanel(false);
        appointmentPanel = new AppointmentPanel();
        billingPanel = new BillingPanel();

        contentPanel.add(homePanel, "DASHBOARD");
        contentPanel.add(patientPanel, "PATIENTS");
        contentPanel.add(doctorPanel, "DOCTORS");
        contentPanel.add(appointmentPanel, "APPOINTMENTS");
        contentPanel.add(billingPanel, "BILLING");

        add(contentPanel, BorderLayout.CENTER);
        navigateTo("DASHBOARD");
    }

    public void navigateTo(String moduleKey) {
        sidebar.setActive(moduleKey);
        switch (moduleKey) {
            case "DASHBOARD":
                homePanel.refreshData();
                break;
            case "PATIENTS":
                patientPanel.refreshData();
                break;
            case "DOCTORS":
                doctorPanel.refreshData();
                break;
            case "APPOINTMENTS":
                appointmentPanel.refreshData();
                break;
            case "BILLING":
                billingPanel.refreshData();
                break;
            default:
                break;
        }
        cardLayout.show(contentPanel, moduleKey);
    }

    private void handleLogout() {
        if (UIUtils.confirm(this, "Are you sure you want to logout?")) {
            UserSession.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}

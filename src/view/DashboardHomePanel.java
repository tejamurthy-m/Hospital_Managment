package view;

import components.StatCard;
import components.UIUtils;
import dao.AppointmentDAO;
import dao.BillDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Patient;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Module 2: Redesigned Dashboard Home with 5 KPIs, Today's Appointments,
 * Recent Patients, Appointment Status Overview, and Quick Actions.
 */
public class DashboardHomePanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();

    private final StatCard totalPatientsCard = new StatCard("Total Patients", "0", UIUtils.TEAL);
    private final StatCard totalDoctorsCard = new StatCard("Total Doctors", "0", new Color(14, 165, 233));
    private final StatCard todaysApptsCard = new StatCard("Today's Appointments", "0", new Color(99, 102, 241));
    private final StatCard completedApptsCard = new StatCard("Completed Appointments", "0", new Color(22, 163, 74));
    private final StatCard totalRevenueCard = new StatCard("Total Revenue", "Rs. 0.00", new Color(234, 88, 12));

    private final DefaultTableModel todaysTableModel;
    private final DefaultTableModel recentPatientsModel;

    private final JProgressBar scheduledBar = new JProgressBar(0, 100);
    private final JProgressBar completedBar = new JProgressBar(0, 100);
    private final JProgressBar cancelledBar = new JProgressBar(0, 100);

    public DashboardHomePanel(User currentUser, Consumer<String> onNavigate) {
        boolean isAdmin = currentUser.isAdmin();

        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        // Welcome & Quick Actions Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel welcomeBox = new JPanel(new GridLayout(2, 1, 0, 2));
        welcomeBox.setOpaque(false);

        JLabel welcomeLabel = new JLabel(isAdmin
                ? "Welcome back, " + currentUser.getUsername()
                : "Welcome, " + currentUser.getUsername() + " (Personal Workspace)");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(UIUtils.TEXT_DARK);

        JLabel subLabel = new JLabel(isAdmin
                ? "Hospital administration overview powered by MySQL"
                : "Your private workspace — add your own patients, doctors, appointments & bills");
        subLabel.setFont(UIUtils.FONT_SMALL);
        subLabel.setForeground(UIUtils.TEXT_MUTED);

        welcomeBox.add(welcomeLabel);
        welcomeBox.add(subLabel);
        headerPanel.add(welcomeBox, BorderLayout.WEST);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickBtns.setOpaque(false);
        JButton addPatientBtn = UIUtils.createPrimaryButton("+ Register Patient");
        JButton bookApptBtn = UIUtils.createNavyButton("+ Book Appointment");
        JButton genBillBtn = UIUtils.createSecondaryButton("Generate Bill");
        JButton refreshBtn = UIUtils.createSecondaryButton("Refresh");

        addPatientBtn.addActionListener(e -> onNavigate.accept("PATIENTS"));
        bookApptBtn.addActionListener(e -> onNavigate.accept("APPOINTMENTS"));
        genBillBtn.addActionListener(e -> onNavigate.accept("BILLING"));
        refreshBtn.addActionListener(e -> refreshData());

        quickBtns.add(addPatientBtn);
        quickBtns.add(bookApptBtn);
        quickBtns.add(genBillBtn);
        quickBtns.add(refreshBtn);
        headerPanel.add(quickBtns, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 5 KPI Cards Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 5, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(totalPatientsCard);
        kpiRow.add(totalDoctorsCard);
        kpiRow.add(todaysApptsCard);
        kpiRow.add(completedApptsCard);
        kpiRow.add(totalRevenueCard);

        // Middle Tables: Today's Appointments + Recent Patients
        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        tablesGrid.setOpaque(false);

        JPanel todaysCard = UIUtils.createCardPanel();
        todaysCard.setLayout(new BorderLayout(0, 10));
        JLabel todaysTitle = new JLabel("Today's Appointments");
        todaysTitle.setFont(UIUtils.FONT_SUBTITLE);
        todaysTitle.setForeground(UIUtils.TEXT_DARK);
        todaysTableModel = new DefaultTableModel(new String[]{"Appt #", "Patient", "Doctor", "Time", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable todaysTable = new JTable(todaysTableModel);
        UIUtils.styleTable(todaysTable);
        todaysCard.add(todaysTitle, BorderLayout.NORTH);
        todaysCard.add(UIUtils.createStyledScrollPane(todaysTable), BorderLayout.CENTER);

        JPanel recentCard = UIUtils.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 10));
        JLabel recentTitle = new JLabel("Recent Patient Registrations");
        recentTitle.setFont(UIUtils.FONT_SUBTITLE);
        recentTitle.setForeground(UIUtils.TEXT_DARK);
        recentPatientsModel = new DefaultTableModel(new String[]{"ID", "Patient Name", "Age", "Phone", "Complaint"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable recentTable = new JTable(recentPatientsModel);
        UIUtils.styleTable(recentTable);
        recentCard.add(recentTitle, BorderLayout.NORTH);
        recentCard.add(UIUtils.createStyledScrollPane(recentTable), BorderLayout.CENTER);

        tablesGrid.add(todaysCard);
        tablesGrid.add(recentCard);

        // Bottom: Appointment Status Overview
        JPanel statusCard = UIUtils.createCardPanel();
        statusCard.setLayout(new BorderLayout(0, 10));
        JLabel statusTitle = new JLabel("Appointment Status Overview");
        statusTitle.setFont(UIUtils.FONT_SUBTITLE);
        statusTitle.setForeground(UIUtils.TEXT_DARK);
        statusCard.add(statusTitle, BorderLayout.NORTH);

        JPanel barsRow = new JPanel(new GridLayout(1, 3, 20, 0));
        barsRow.setOpaque(false);
        barsRow.add(createProgressGroup("Scheduled", scheduledBar, new Color(37, 99, 235)));
        barsRow.add(createProgressGroup("Completed", completedBar, new Color(22, 163, 74)));
        barsRow.add(createProgressGroup("Cancelled", cancelledBar, UIUtils.DANGER));
        statusCard.add(barsRow, BorderLayout.CENTER);

        JPanel centerStack = new JPanel(new BorderLayout(0, 16));
        centerStack.setOpaque(false);
        centerStack.add(kpiRow, BorderLayout.NORTH);
        centerStack.add(tablesGrid, BorderLayout.CENTER);
        centerStack.add(statusCard, BorderLayout.SOUTH);

        add(centerStack, BorderLayout.CENTER);
    }

    private JPanel createProgressGroup(String label, JProgressBar bar, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = UIUtils.createFormLabel(label.toUpperCase());
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(UIUtils.BG_LIGHT);
        bar.setFont(UIUtils.FONT_SMALL);
        p.add(lbl, BorderLayout.NORTH);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    public void refreshData() {
        SwingWorker<DashboardSnapshot, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardSnapshot doInBackground() throws Exception {
                DashboardSnapshot snap = new DashboardSnapshot();
                snap.totalPatients = patientDAO.getTotalPatients();
                snap.totalDoctors = doctorDAO.getTotalDoctors();
                snap.todaysCount = appointmentDAO.getTodaysAppointmentsCount();
                snap.totalAppts = appointmentDAO.getTotalAppointments();
                snap.scheduledCount = appointmentDAO.getScheduledAppointments();
                snap.completedCount = appointmentDAO.getCompletedAppointments();
                snap.cancelledCount = appointmentDAO.getCancelledAppointments();
                snap.totalRevenue = billDAO.getTotalRevenue();
                snap.todaysList = appointmentDAO.getTodaysAppointments();
                snap.recentPatients = patientDAO.getRecentPatients(6);
                return snap;
            }

            @Override
            protected void done() {
                try {
                    DashboardSnapshot s = get();
                    totalPatientsCard.setValue(String.valueOf(s.totalPatients));
                    totalDoctorsCard.setValue(String.valueOf(s.totalDoctors));
                    todaysApptsCard.setValue(String.valueOf(s.todaysCount));
                    completedApptsCard.setValue(String.valueOf(s.completedCount));
                    totalRevenueCard.setValue(String.format("Rs. %.2f", s.totalRevenue));

                    todaysTableModel.setRowCount(0);
                    for (Appointment a : s.todaysList) {
                        todaysTableModel.addRow(new Object[]{
                                a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                                a.getAppointmentTime(), a.getStatus()
                        });
                    }

                    recentPatientsModel.setRowCount(0);
                    for (Patient p : s.recentPatients) {
                        recentPatientsModel.addRow(new Object[]{
                                p.getId(), p.getName(), p.getAge(), p.getPhone(), p.getDisease()
                        });
                    }

                    int total = Math.max(1, s.totalAppts);
                    int schedPct = (int) Math.round((s.scheduledCount * 100.0) / total);
                    int compPct = (int) Math.round((s.completedCount * 100.0) / total);
                    int cancPct = (int) Math.round((s.cancelledCount * 100.0) / total);

                    scheduledBar.setValue(schedPct);
                    scheduledBar.setString(s.scheduledCount + " (" + schedPct + "%)");
                    completedBar.setValue(compPct);
                    completedBar.setString(s.completedCount + " (" + compPct + "%)");
                    cancelledBar.setValue(cancPct);
                    cancelledBar.setString(s.cancelledCount + " (" + cancPct + "%)");
                } catch (Exception ex) {
                    UIUtils.showError(DashboardHomePanel.this, "Failed to load dashboard: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private static class DashboardSnapshot {
        int totalPatients, totalDoctors, todaysCount, totalAppts;
        int scheduledCount, completedCount, cancelledCount;
        double totalRevenue;
        ArrayList<Appointment> todaysList;
        ArrayList<Patient> recentPatients;
    }
}

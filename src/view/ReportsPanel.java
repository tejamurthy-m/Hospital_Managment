package view;

import components.StatCard;
import components.UIUtils;
import dao.AppointmentDAO;
import dao.BillDAO;
import dao.PatientDAO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;

/**
 * Reports and Analytics module with MySQL metrics, custom Swing bar chart, and doctor breakdown.
 */
public class ReportsPanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();

    private final StatCard patientsCard = new StatCard("Total Patients", "0", UIUtils.TEAL);
    private final StatCard totalApptsCard = new StatCard("Total Appointments", "0", new Color(99, 102, 241));
    private final StatCard completedCard = new StatCard("Completed", "0", new Color(22, 163, 74));
    private final StatCard cancelledCard = new StatCard("Cancelled", "0", UIUtils.DANGER);
    private final StatCard revenueCard = new StatCard("Total Revenue", "Rs. 0.00", new Color(234, 88, 12));

    private final DoctorBarChartPanel chartPanel = new DoctorBarChartPanel();
    private final DefaultTableModel doctorTableModel;

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        JButton refreshBtn = UIUtils.createNavyButton("Refresh Reports");
        refreshBtn.addActionListener(e -> refreshData());
        topBar.add(title, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // KPI Row
        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(patientsCard);
        kpiGrid.add(totalApptsCard);
        kpiGrid.add(completedCard);
        kpiGrid.add(cancelledCard);
        kpiGrid.add(revenueCard);

        // Chart + Doctor Breakdown Table
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        splitPanel.setOpaque(false);

        JPanel chartCard = UIUtils.createCardPanel();
        chartCard.setLayout(new BorderLayout(0, 10));
        JLabel chartTitle = new JLabel("Doctor-wise Appointment Volume");
        chartTitle.setFont(UIUtils.FONT_SUBTITLE);
        chartTitle.setForeground(UIUtils.TEXT_DARK);
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = new JLabel("Doctor Performance Summary");
        tableTitle.setFont(UIUtils.FONT_SUBTITLE);
        tableTitle.setForeground(UIUtils.TEXT_DARK);

        doctorTableModel = new DefaultTableModel(
                new String[]{"Doctor Name", "Specialization", "Total Appts", "Completed"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable doctorTable = new JTable(doctorTableModel);
        UIUtils.styleTable(doctorTable);
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(UIUtils.createStyledScrollPane(doctorTable), BorderLayout.CENTER);

        splitPanel.add(chartCard);
        splitPanel.add(tableCard);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(kpiGrid, BorderLayout.NORTH);
        center.add(splitPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    public void refreshData() {
        SwingWorker<ReportData, Void> worker = new SwingWorker<>() {
            @Override
            protected ReportData doInBackground() throws Exception {
                ReportData data = new ReportData();
                data.totalPatients = patientDAO.getTotalPatients();
                data.totalAppts = appointmentDAO.getTotalAppointments();
                data.completedAppts = appointmentDAO.getCompletedAppointments();
                data.cancelledAppts = appointmentDAO.getCancelledAppointments();
                data.totalRevenue = billDAO.getTotalRevenue();
                data.doctorCounts = appointmentDAO.getDoctorAppointmentCounts();
                return data;
            }

            @Override
            protected void done() {
                try {
                    ReportData d = get();
                    patientsCard.setValue(String.valueOf(d.totalPatients));
                    totalApptsCard.setValue(String.valueOf(d.totalAppts));
                    completedCard.setValue(String.valueOf(d.completedAppts));
                    cancelledCard.setValue(String.valueOf(d.cancelledAppts));
                    revenueCard.setValue(String.format("Rs. %.2f", d.totalRevenue));

                    doctorTableModel.setRowCount(0);
                    for (Object[] row : d.doctorCounts) {
                        doctorTableModel.addRow(row);
                    }
                    chartPanel.setData(d.doctorCounts);
                } catch (Exception ex) {
                    UIUtils.showError(ReportsPanel.this, "Failed to load reports: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private static class ReportData {
        int totalPatients;
        int totalAppts;
        int completedAppts;
        int cancelledAppts;
        double totalRevenue;
        ArrayList<Object[]> doctorCounts;
    }

    /**
     * Lightweight Swing Graphics2D horizontal bar chart for doctor appointment counts.
     */
    private static class DoctorBarChartPanel extends JPanel {
        private ArrayList<Object[]> data = new ArrayList<>();

        DoctorBarChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(380, 260));
        }

        void setData(ArrayList<Object[]> data) {
            this.data = data != null ? data : new ArrayList<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (data.isEmpty()) {
                g2.setFont(UIUtils.FONT_REGULAR);
                g2.setColor(UIUtils.TEXT_MUTED);
                g2.drawString("No doctor appointment data available yet.", 20, 40);
                g2.dispose();
                return;
            }

            int maxCount = 1;
            for (Object[] row : data) {
                int count = ((Number) row[2]).intValue();
                if (count > maxCount) {
                    maxCount = count;
                }
            }

            int y = 20;
            int barHeight = 28;
            int gap = 16;
            int labelWidth = 150;
            int maxBarWidth = Math.max(80, getWidth() - labelWidth - 65);

            for (int i = 0; i < Math.min(data.size(), 6); i++) {
                Object[] row = data.get(i);
                String name = String.valueOf(row[0]);
                if (name.length() > 18) {
                    name = name.substring(0, 16) + "..";
                }
                int count = ((Number) row[2]).intValue();

                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.setColor(UIUtils.TEXT_DARK);
                g2.drawString(name, 8, y + 19);

                // Background track
                g2.setColor(UIUtils.BG_LIGHT);
                g2.fillRoundRect(labelWidth, y, maxBarWidth, barHeight, 8, 8);

                // Value bar
                int barW = count == 0 ? 0 : Math.max(14, (int) ((count / (double) maxCount) * maxBarWidth));
                g2.setColor(UIUtils.TEAL);
                g2.fillRoundRect(labelWidth, y, barW, barHeight, 8, 8);

                // Count label
                g2.setColor(UIUtils.TEXT_DARK);
                g2.drawString(String.valueOf(count), labelWidth + barW + 8, y + 19);

                y += barHeight + gap;
            }
            g2.dispose();
        }
    }
}

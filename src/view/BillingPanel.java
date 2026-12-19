package view;

import components.UIUtils;
import dao.AppointmentDAO;
import dao.BillDAO;
import model.Appointment;
import model.Bill;
import service.BillingService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Module 5B: Billing Management (Generate Bill, Calculate Total, View History, Print Receipt).
 */
public class BillingPanel extends JPanel {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();
    private final BillingService billingService = new BillingService();

    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JTextField patientNameField = UIUtils.createStyledTextField(16);
    private final JTextField consultationFeeField = UIUtils.createStyledTextField(10);
    private final JTextField additionalChargesField = UIUtils.createStyledTextField(10);
    private final JTextField totalAmountField = UIUtils.createStyledTextField(10);

    private final DefaultTableModel tableModel;
    private final JTable billTable;
    private ArrayList<Bill> loadedBills = new ArrayList<>();

    public BillingPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Billing & Receipt Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // Billing Form Card
        JPanel formCard = UIUtils.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        patientNameField.setEditable(false);
        patientNameField.setBackground(UIUtils.BG_LIGHT);
        consultationFeeField.setEditable(false);
        consultationFeeField.setBackground(UIUtils.BG_LIGHT);
        totalAmountField.setEditable(false);
        totalAmountField.setBackground(new ColorHighlightHelper().totalBg());
        totalAmountField.setFont(UIUtils.FONT_BOLD);
        additionalChargesField.setText("0.00");

        appointmentCombo.setFont(UIUtils.FONT_REGULAR);
        appointmentCombo.addActionListener(e -> onAppointmentSelected());

        // Row 0
        gbc.gridy = 0;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Select Appointment *"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formCard.add(appointmentCombo, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Patient"), gbc);
        gbc.gridx = 5; formCard.add(patientNameField, gbc);

        // Row 1
        gbc.gridy = 1;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Consultation Fee (Rs.)"), gbc);
        gbc.gridx = 1; formCard.add(consultationFeeField, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Additional Charges (Rs.)"), gbc);
        gbc.gridx = 3; formCard.add(additionalChargesField, gbc);
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Total Amount (Rs.)"), gbc);
        gbc.gridx = 5; formCard.add(totalAmountField, gbc);

        // Row 2: Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton calcBtn = UIUtils.createSecondaryButton("Calculate Total");
        JButton generateBtn = UIUtils.createPrimaryButton("Generate & Save Bill");
        JButton receiptBtn = UIUtils.createNavyButton("View / Print Receipt");

        calcBtn.addActionListener(e -> updateTotalField());
        generateBtn.addActionListener(e -> generateAndSaveBill());
        receiptBtn.addActionListener(e -> openSelectedReceipt());

        btnRow.add(calcBtn);
        btnRow.add(generateBtn);
        btnRow.add(receiptBtn);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);

        // Bills History Table
        String[] columns = {"Bill ID", "Appt ID", "Patient", "Doctor", "Consultation (Rs.)", "Additional (Rs.)", "Total (Rs.)", "Bill Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        billTable = new JTable(tableModel);
        UIUtils.styleTable(billTable);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 14));
        centerContainer.setOpaque(false);
        centerContainer.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(billTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    private static class ColorHighlightHelper {
        java.awt.Color totalBg() {
            return new java.awt.Color(240, 253, 250);
        }
    }

    public void refreshData() {
        try {
            appointmentCombo.removeAllItems();
            for (Appointment a : appointmentDAO.getUnbilledAppointments()) {
                appointmentCombo.addItem(a);
            }
            onAppointmentSelected();

            loadedBills = billDAO.getAllBills();
            tableModel.setRowCount(0);
            for (Bill b : loadedBills) {
                tableModel.addRow(new Object[]{
                        b.getBillId(),
                        b.getAppointmentId(),
                        b.getPatientName(),
                        b.getDoctorName(),
                        String.format("%.2f", b.getConsultationFee()),
                        String.format("%.2f", b.getAdditionalCharges()),
                        String.format("%.2f", b.getTotalAmount()),
                        b.getBillDate()
                });
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error loading billing data: " + ex.getMessage());
        }
    }

    private void onAppointmentSelected() {
        Appointment selected = (Appointment) appointmentCombo.getSelectedItem();
        if (selected == null) {
            patientNameField.setText("");
            consultationFeeField.setText("0.00");
            totalAmountField.setText("0.00");
            return;
        }
        patientNameField.setText(selected.getPatientName());
        try {
            double fee = billDAO.getConsultationFeeForAppointment(selected.getAppointmentId());
            consultationFeeField.setText(String.format("%.2f", fee));
            updateTotalField();
        } catch (SQLException ex) {
            UIUtils.showError(this, "Could not fetch consultation fee: " + ex.getMessage());
        }
    }

    private void updateTotalField() {
        try {
            double fee = Double.parseDouble(consultationFeeField.getText().trim());
            double additional = Double.parseDouble(additionalChargesField.getText().trim());
            double total = billingService.calculateTotal(fee, additional);
            totalAmountField.setText(String.format("%.2f", total));
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Enter a valid numeric amount for Additional Charges.");
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        }
    }

    private void generateAndSaveBill() {
        Appointment selected = (Appointment) appointmentCombo.getSelectedItem();
        if (selected == null) {
            UIUtils.showError(this, "No unbilled appointment selected.");
            return;
        }
        try {
            double fee = Double.parseDouble(consultationFeeField.getText().trim());
            double additional = Double.parseDouble(additionalChargesField.getText().trim());

            Bill bill = billingService.generateBill(selected, fee, additional);
            additionalChargesField.setText("0.00");
            refreshData();
            showReceiptDialog(bill);
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Please enter a valid number for Additional Charges.");
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while saving bill: " + ex.getMessage());
        }
    }

    private void openSelectedReceipt() {
        int row = billTable.getSelectedRow();
        if (row < 0 || row >= loadedBills.size()) {
            UIUtils.showError(this, "Please select a bill from the table to view or print its receipt.");
            return;
        }
        showReceiptDialog(loadedBills.get(row));
    }

    private void showReceiptDialog(Bill bill) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Bill Summary - #" + bill.getBillId());
        dialog.setSize(440, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 10));

        JTextArea area = new JTextArea(bill.toSummaryText());
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton printBtn = UIUtils.createPrimaryButton("Print Receipt");
        JButton closeBtn = UIUtils.createSecondaryButton("Close");

        printBtn.addActionListener(e -> {
            try {
                area.print();
            } catch (PrinterException ex) {
                UIUtils.showError(dialog, "Printing failed: " + ex.getMessage());
            }
        });
        closeBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}

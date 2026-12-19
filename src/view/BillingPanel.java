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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Module 5B: Billing Management with auto-total calculation and printable receipts.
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
        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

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

        patientNameField.setEditable(false);
        patientNameField.setBackground(UIUtils.BG_LIGHT);
        consultationFeeField.setEditable(false);
        consultationFeeField.setBackground(UIUtils.BG_LIGHT);
        totalAmountField.setEditable(false);
        totalAmountField.setBackground(UIUtils.TEAL_SOFT);
        totalAmountField.setFont(UIUtils.FONT_BOLD);
        additionalChargesField.setText("0.00");

        // Auto-calculate total as user types additional charges
        additionalChargesField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateTotalSilently(); }
            @Override public void removeUpdate(DocumentEvent e) { updateTotalSilently(); }
            @Override public void changedUpdate(DocumentEvent e) { updateTotalSilently(); }
        });

        UIUtils.styleComboBox(appointmentCombo);
        appointmentCombo.addActionListener(e -> onAppointmentSelected());

        gbc.gridy = 0;
        gbc.weightx = 2.0; gbc.gridx = 0; gbc.gridwidth = 2; formCard.add(fieldGroup("SELECT UNBILLED APPOINTMENT *", appointmentCombo), gbc);
        gbc.gridwidth = 1;
        gbc.weightx = 1.0; gbc.gridx = 2; formCard.add(fieldGroup("PATIENT NAME", patientNameField), gbc);

        gbc.gridy = 1;
        gbc.weightx = 1.0; gbc.gridx = 0; formCard.add(fieldGroup("CONSULTATION FEE (RS.)", consultationFeeField), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; formCard.add(fieldGroup("ADDITIONAL CHARGES (RS.)", additionalChargesField), gbc);
        gbc.weightx = 1.0; gbc.gridx = 2; formCard.add(fieldGroup("TOTAL AMOUNT (RS.)", totalAmountField), gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton generateBtn = UIUtils.createPrimaryButton("Generate & Save Bill");
        JButton receiptBtn = UIUtils.createNavyButton("View / Print Receipt");

        generateBtn.addActionListener(e -> generateAndSaveBill());
        receiptBtn.addActionListener(e -> openSelectedReceipt());

        btnRow.add(generateBtn);
        btnRow.add(receiptBtn);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(10, 8, 2, 8);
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
        billTable.getColumnModel().getColumn(0).setMaxWidth(65);
        billTable.getColumnModel().getColumn(1).setMaxWidth(65);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 16));
        centerContainer.setOpaque(false);
        centerContainer.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIUtils.createStyledScrollPane(billTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    private JPanel fieldGroup(String labelText, Component input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UIUtils.createFormLabel(labelText), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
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
            updateTotalSilently();
        } catch (SQLException ex) {
            UIUtils.showError(this, "Could not fetch consultation fee: " + ex.getMessage());
        }
    }

    private void updateTotalSilently() {
        try {
            double fee = Double.parseDouble(consultationFeeField.getText().trim());
            String addText = additionalChargesField.getText().trim();
            double additional = addText.isEmpty() ? 0.0 : Double.parseDouble(addText);
            if (additional < 0) {
                totalAmountField.setText("Invalid");
                return;
            }
            totalAmountField.setText(String.format("%.2f", billingService.calculateTotal(fee, additional)));
        } catch (NumberFormatException ex) {
            totalAmountField.setText("Invalid");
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
            UIUtils.showError(this, "Select a bill row from the table to view or print its receipt.");
            return;
        }
        showReceiptDialog(loadedBills.get(row));
    }

    private void showReceiptDialog(Bill bill) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Bill Receipt - #" + bill.getBillId());
        dialog.setSize(450, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 10));
        dialog.getContentPane().setBackground(Color.WHITE);

        JTextArea area = new JTextArea(bill.toSummaryText());
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(Color.WHITE);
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

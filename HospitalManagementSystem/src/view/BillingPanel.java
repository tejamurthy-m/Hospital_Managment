package view;

import components.UIStyle;
import dao.AppointmentDAO;
import dao.BillDAO;
import model.Appointment;
import model.Bill;
import service.BillingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Module 5 (Part B): Billing Management Panel with automatic calculation,
 * transactional persistence, history table, and printable bill summary.
 */
public class BillingPanel extends JPanel {

    private final JComboBox<Appointment> appointmentBox = new JComboBox<>();
    private final JTextField patientField = UIStyle.createTextField();
    private final JTextField feeField = UIStyle.createTextField();
    private final JTextField extraChargesField = UIStyle.createTextField();
    private final JTextField totalField = UIStyle.createTextField();
    private final JTextField dateField = UIStyle.createTextField();
    private final JTextArea receiptArea = new JTextArea();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();
    private final BillingService billingService = new BillingService();
    private ArrayList<Bill> cachedBills = new ArrayList<>();

    public BillingPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Billing & Invoices");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.TEXT_DARK);

        // Left: Form Card, Right: Receipt Summary Card
        JPanel topSplit = new JPanel(new GridLayout(1, 2, 16, 0));
        topSplit.setBackground(UIStyle.BG_LIGHT);

        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new BorderLayout(0, 12));

        patientField.setEditable(false);
        patientField.setBackground(UIStyle.BG_LIGHT);
        feeField.setEditable(false);
        feeField.setBackground(UIStyle.BG_LIGHT);
        totalField.setEditable(false);
        totalField.setBackground(UIStyle.BG_LIGHT);
        totalField.setFont(UIStyle.FONT_BOLD);
        extraChargesField.setText("0.00");
        dateField.setText(LocalDate.now().toString());
        appointmentBox.setFont(UIStyle.FONT_BODY);

        JPanel fieldsGrid = new JPanel(new GridLayout(3, 2, 12, 10));
        fieldsGrid.setBackground(UIStyle.WHITE);
        fieldsGrid.add(labeled("Select Appointment *", appointmentBox));
        fieldsGrid.add(labeled("Patient", patientField));
        fieldsGrid.add(labeled("Consultation Fee (Rs.)", feeField));
        fieldsGrid.add(labeled("Additional Charges (Rs.)", extraChargesField));
        fieldsGrid.add(labeled("Total Amount (Rs.)", totalField));
        fieldsGrid.add(labeled("Bill Date (YYYY-MM-DD)", dateField));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(UIStyle.WHITE);
        JButton generateBtn = UIStyle.createButton("Generate & Save Bill", UIStyle.TEAL);
        JButton printBtn = UIStyle.createButton("Print Summary", UIStyle.LIGHT_BLUE);
        btnRow.add(generateBtn);
        btnRow.add(printBtn);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        // Receipt Preview Card
        JPanel receiptCard = UIStyle.createCardPanel();
        receiptCard.setLayout(new BorderLayout(0, 8));
        JLabel receiptTitle = new JLabel("Bill Summary Preview");
        receiptTitle.setFont(UIStyle.FONT_SUBTITLE);
        receiptTitle.setForeground(UIStyle.TEXT_DARK);

        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        receiptArea.setBackground(UIStyle.BG_LIGHT);
        receiptArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        receiptCard.add(receiptTitle, BorderLayout.NORTH);
        receiptCard.add(new JScrollPane(receiptArea), BorderLayout.CENTER);

        topSplit.add(formCard);
        topSplit.add(receiptCard);

        // Previous Bills Table
        tableModel = new DefaultTableModel(
                new String[]{"Bill ID", "Appt ID", "Patient", "Doctor", "Consult Fee", "Extra Charges", "Total", "Bill Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(UIStyle.BG_LIGHT);
        center.add(topSplit, BorderLayout.NORTH);
        center.add(tableScroll, BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // Listeners
        appointmentBox.addActionListener(e -> onAppointmentSelected());
        extraChargesField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { recalculateTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { recalculateTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { recalculateTotal(); }
        });
        generateBtn.addActionListener(e -> generateAndSaveBill());
        printBtn.addActionListener(e -> printSummary());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                if (row < cachedBills.size()) {
                    receiptArea.setText(billingService.formatBillSummary(cachedBills.get(row)));
                }
            }
        });

        refreshData();
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(UIStyle.WHITE);
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.FONT_SMALL);
        lbl.setForeground(UIStyle.TEXT_MUTED);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public void refreshData() {
        try {
            appointmentBox.removeAllItems();
            for (Appointment a : appointmentDAO.getAllAppointments()) {
                if (!"Cancelled".equalsIgnoreCase(a.getStatus())) {
                    appointmentBox.addItem(a);
                }
            }
            onAppointmentSelected();

            cachedBills = billDAO.getAllBills();
            tableModel.setRowCount(0);
            for (Bill b : cachedBills) {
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
            JOptionPane.showMessageDialog(this, "Failed to load billing data: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAppointmentSelected() {
        Appointment selected = (Appointment) appointmentBox.getSelectedItem();
        if (selected == null) {
            patientField.setText("");
            feeField.setText("0.00");
            totalField.setText("0.00");
            return;
        }
        patientField.setText(selected.getPatientName());
        feeField.setText(String.format("%.2f", selected.getDoctorFee()));
        recalculateTotal();
    }

    private void recalculateTotal() {
        try {
            double fee = Double.parseDouble(feeField.getText().trim().isEmpty() ? "0" : feeField.getText().trim());
            double extra = Double.parseDouble(extraChargesField.getText().trim().isEmpty() ? "0" : extraChargesField.getText().trim());
            double total = billingService.calculateTotal(fee, extra);
            totalField.setText(String.format("%.2f", total));
        } catch (IllegalArgumentException ex) {
            totalField.setText("Invalid");
        }
    }

    private void generateAndSaveBill() {
        Appointment selected = (Appointment) appointmentBox.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an appointment.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double fee = Double.parseDouble(feeField.getText().trim());
            double extra = Double.parseDouble(extraChargesField.getText().trim());
            double total = billingService.calculateTotal(fee, extra);

            Bill bill = new Bill(0, selected.getPatientId(), selected.getAppointmentId(),
                    fee, extra, total, dateField.getText());
            bill.setPatientName(selected.getPatientName());
            bill.setDoctorName(selected.getDoctorName());

            billingService.generateBill(bill);
            receiptArea.setText(billingService.formatBillSummary(bill));
            JOptionPane.showMessageDialog(this, "Bill saved and appointment marked Completed.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            extraChargesField.setText("0.00");
            refreshData();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printSummary() {
        if (receiptArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a bill or generate one first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            receiptArea.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Printing failed: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

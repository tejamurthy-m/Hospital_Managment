package view;

import components.UIUtils;
import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Doctor;
import model.Patient;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Module 5A: Appointment Management (Book, View, Update, Complete, Cancel).
 */
public class AppointmentPanel extends JPanel {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    private final JTextField idField = UIUtils.createStyledTextField(6);
    private final JComboBox<Patient> patientCombo = new JComboBox<>();
    private final JComboBox<Doctor> doctorCombo = new JComboBox<>();
    private final JTextField dateField = UIUtils.createStyledTextField(12);
    private final JComboBox<String> timeCombo = new JComboBox<>(new String[]{
            "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
            "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM"
    });
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{
            "Scheduled", "Completed", "Cancelled"
    });

    private final DefaultTableModel tableModel;
    private final JTable appointmentTable;

    public AppointmentPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Appointment Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = UIUtils.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        idField.setEditable(false);
        idField.setBackground(UIUtils.BG_LIGHT);
        dateField.setText(LocalDate.now().toString());
        dateField.setToolTipText("Format: YYYY-MM-DD");

        patientCombo.setFont(UIUtils.FONT_REGULAR);
        doctorCombo.setFont(UIUtils.FONT_REGULAR);
        timeCombo.setFont(UIUtils.FONT_REGULAR);
        statusCombo.setFont(UIUtils.FONT_REGULAR);

        // Row 0
        gbc.gridy = 0;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Appt ID (Auto)"), gbc);
        gbc.gridx = 1; formCard.add(idField, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Select Patient *"), gbc);
        gbc.gridx = 3; formCard.add(patientCombo, gbc);
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Select Doctor *"), gbc);
        gbc.gridx = 5; formCard.add(doctorCombo, gbc);

        // Row 1
        gbc.gridy = 1;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Date (YYYY-MM-DD) *"), gbc);
        gbc.gridx = 1; formCard.add(dateField, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Time Slot *"), gbc);
        gbc.gridx = 3; formCard.add(timeCombo, gbc);
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Status"), gbc);
        gbc.gridx = 5; formCard.add(statusCombo, gbc);

        // Row 2: Action Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton bookBtn = UIUtils.createPrimaryButton("Book Appointment");
        JButton updateBtn = UIUtils.createNavyButton("Update Details");
        JButton completeBtn = UIUtils.createPrimaryButton("Mark Completed");
        JButton cancelBtn = UIUtils.createDangerButton("Cancel Appointment");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear");

        bookBtn.addActionListener(e -> bookAppointment());
        updateBtn.addActionListener(e -> updateAppointment());
        completeBtn.addActionListener(e -> changeSelectedStatus("Completed"));
        cancelBtn.addActionListener(e -> changeSelectedStatus("Cancelled"));
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(bookBtn);
        btnRow.add(updateBtn);
        btnRow.add(completeBtn);
        btnRow.add(cancelBtn);
        btnRow.add(clearBtn);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);

        // Table
        String[] columns = {"Appt ID", "Patient ID", "Patient Name", "Doctor ID", "Doctor Name", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentTable = new JTable(tableModel);
        UIUtils.styleTable(appointmentTable);
        appointmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel centerContainer = new JPanel(new BorderLayout(0, 14));
        centerContainer.setOpaque(false);
        centerContainer.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(appointmentTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            loadDropdowns();
            loadTable(appointmentDAO.getAllAppointments());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error loading appointments: " + ex.getMessage());
        }
    }

    private void loadDropdowns() throws SQLException {
        patientCombo.removeAllItems();
        for (Patient p : patientDAO.getAllPatients()) {
            patientCombo.addItem(p);
        }

        doctorCombo.removeAllItems();
        for (Doctor d : doctorDAO.getAllDoctors()) {
            doctorCombo.addItem(d);
        }
    }

    private void loadTable(ArrayList<Appointment> list) {
        tableModel.setRowCount(0);
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{
                    a.getAppointmentId(), a.getPatientId(), a.getPatientName(),
                    a.getDoctorId(), a.getDoctorName(), a.getAppointmentDate(),
                    a.getAppointmentTime(), a.getStatus()
            });
        }
    }

    private void bookAppointment() {
        Patient patient = (Patient) patientCombo.getSelectedItem();
        Doctor doctor = (Doctor) doctorCombo.getSelectedItem();
        if (patient == null || doctor == null) {
            UIUtils.showError(this, "Please register at least one patient and one doctor before booking.");
            return;
        }
        try {
            Date sqlDate = Date.valueOf(dateField.getText().trim());
            Appointment appt = new Appointment(
                    patient.getId(),
                    doctor.getId(),
                    sqlDate,
                    (String) timeCombo.getSelectedItem(),
                    "Scheduled"
            );
            if (appointmentDAO.bookAppointment(appt)) {
                UIUtils.showSuccess(this, "Appointment booked! ID: #" + appt.getAppointmentId());
                clearForm();
                refreshData();
            }
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, "Invalid date or input. Use YYYY-MM-DD format (e.g., 2026-12-20).");
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while booking appointment: " + ex.getMessage());
        }
    }

    private void updateAppointment() {
        if (idField.getText().trim().isEmpty()) {
            UIUtils.showError(this, "Select an appointment from the table to update.");
            return;
        }
        Patient patient = (Patient) patientCombo.getSelectedItem();
        Doctor doctor = (Doctor) doctorCombo.getSelectedItem();
        if (patient == null || doctor == null) {
            UIUtils.showError(this, "Valid patient and doctor must be selected.");
            return;
        }
        try {
            Appointment appt = new Appointment(
                    patient.getId(),
                    doctor.getId(),
                    Date.valueOf(dateField.getText().trim()),
                    (String) timeCombo.getSelectedItem(),
                    (String) statusCombo.getSelectedItem()
            );
            appt.setAppointmentId(Integer.parseInt(idField.getText().trim()));

            if (appointmentDAO.updateAppointment(appt)) {
                UIUtils.showSuccess(this, "Appointment updated successfully.");
                clearForm();
                refreshData();
            }
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, "Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while updating appointment: " + ex.getMessage());
        }
    }

    private void changeSelectedStatus(String newStatus) {
        if (idField.getText().trim().isEmpty()) {
            UIUtils.showError(this, "Please select an appointment from the table first.");
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        if (newStatus.equals("Cancelled") && !UIUtils.confirm(this, "Cancel Appointment #" + id + "?")) {
            return;
        }
        try {
            if (appointmentDAO.updateStatus(id, newStatus)) {
                UIUtils.showSuccess(this, "Appointment #" + id + " marked as " + newStatus + ".");
                clearForm();
                refreshData();
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to update status: " + ex.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = appointmentTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(tableModel.getValueAt(row, 0).toString());
        int patientId = Integer.parseInt(tableModel.getValueAt(row, 1).toString());
        int doctorId = Integer.parseInt(tableModel.getValueAt(row, 3).toString());
        dateField.setText(tableModel.getValueAt(row, 5).toString());
        timeCombo.setSelectedItem(tableModel.getValueAt(row, 6).toString());
        statusCombo.setSelectedItem(tableModel.getValueAt(row, 7).toString());

        selectPatientById(patientId);
        selectDoctorById(doctorId);
    }

    private void selectPatientById(int patientId) {
        for (int i = 0; i < patientCombo.getItemCount(); i++) {
            if (patientCombo.getItemAt(i).getId() == patientId) {
                patientCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectDoctorById(int doctorId) {
        for (int i = 0; i < doctorCombo.getItemCount(); i++) {
            if (doctorCombo.getItemAt(i).getId() == doctorId) {
                doctorCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        idField.setText("");
        dateField.setText(LocalDate.now().toString());
        timeCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        appointmentTable.clearSelection();
    }
}

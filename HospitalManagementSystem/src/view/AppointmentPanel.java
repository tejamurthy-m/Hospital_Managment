package view;

import components.UIStyle;
import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Doctor;
import model.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Module 5 (Part A): Appointment Management Panel.
 */
public class AppointmentPanel extends JPanel {

    private final JTextField idField = UIStyle.createTextField();
    private final JComboBox<Patient> patientBox = new JComboBox<>();
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JTextField dateField = UIStyle.createTextField();
    private final JTextField timeField = UIStyle.createTextField();
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Scheduled", "Completed", "Cancelled"});

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public AppointmentPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Appointment Management");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.TEXT_DARK);

        // Form Card
        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new BorderLayout(0, 12));

        idField.setEditable(false);
        idField.setBackground(UIStyle.BG_LIGHT);
        patientBox.setFont(UIStyle.FONT_BODY);
        doctorBox.setFont(UIStyle.FONT_BODY);
        statusBox.setFont(UIStyle.FONT_BODY);
        dateField.setText(LocalDate.now().toString());
        timeField.setText("10:00:00");

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 3, 12, 10));
        fieldsGrid.setBackground(UIStyle.WHITE);
        fieldsGrid.add(labeled("Appointment ID (Auto)", idField));
        fieldsGrid.add(labeled("Select Patient *", patientBox));
        fieldsGrid.add(labeled("Select Doctor *", doctorBox));
        fieldsGrid.add(labeled("Date (YYYY-MM-DD) *", dateField));
        fieldsGrid.add(labeled("Time (HH:MM:SS) *", timeField));
        fieldsGrid.add(labeled("Status *", statusBox));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(UIStyle.WHITE);
        JButton bookBtn = UIStyle.createButton("Book Appointment", UIStyle.TEAL);
        JButton updateBtn = UIStyle.createButton("Update", UIStyle.LIGHT_BLUE);
        JButton cancelBtn = UIStyle.createButton("Cancel Appointment", UIStyle.DANGER);
        JButton clearBtn = UIStyle.createButton("Clear", UIStyle.TEXT_MUTED);
        btnRow.add(bookBtn);
        btnRow.add(updateBtn);
        btnRow.add(cancelBtn);
        btnRow.add(clearBtn);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"Appt ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(UIStyle.BG_LIGHT);
        center.add(formCard, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        bookBtn.addActionListener(e -> bookAppointment());
        updateBtn.addActionListener(e -> updateAppointment());
        cancelBtn.addActionListener(e -> cancelAppointment());
        clearBtn.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromRow(table.getSelectedRow());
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
            patientBox.removeAllItems();
            for (Patient p : patientDAO.getAllPatients()) {
                patientBox.addItem(p);
            }
            doctorBox.removeAllItems();
            for (Doctor d : doctorDAO.getAllDoctors()) {
                doctorBox.addItem(d);
            }
            ArrayList<Appointment> appts = appointmentDAO.getAllAppointments();
            tableModel.setRowCount(0);
            for (Appointment a : appts) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(),
                        a.getPatientId() + " - " + a.getPatientName(),
                        a.getDoctorId() + " - " + a.getDoctorName(),
                        a.getAppointmentDate(),
                        a.getAppointmentTime(),
                        a.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load appointments: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bookAppointment() {
        try {
            Appointment appt = buildFromForm(0);
            appointmentDAO.addAppointment(appt);
            JOptionPane.showMessageDialog(this, "Appointment booked successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAppointment() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Appointment appt = buildFromForm(id);
            appointmentDAO.updateAppointment(appt);
            JOptionPane.showMessageDialog(this, "Appointment updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelAppointment() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table to cancel.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel this appointment?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idField.getText().trim());
            appointmentDAO.updateStatus(id, "Cancelled");
            JOptionPane.showMessageDialog(this, "Appointment cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Appointment buildFromForm(int id) {
        Patient p = (Patient) patientBox.getSelectedItem();
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        if (p == null || d == null) {
            throw new IllegalArgumentException("Both patient and doctor must be selected.");
        }
        return new Appointment(
                id,
                p.getId(),
                d.getId(),
                dateField.getText(),
                timeField.getText(),
                (String) statusBox.getSelectedItem()
        );
    }

    private void populateFormFromRow(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        String patientStr = tableModel.getValueAt(row, 1).toString();
        String doctorStr = tableModel.getValueAt(row, 2).toString();
        int pid = Integer.parseInt(patientStr.split(" - ")[0].trim());
        int did = Integer.parseInt(doctorStr.split(" - ")[0].trim());

        for (int i = 0; i < patientBox.getItemCount(); i++) {
            if (patientBox.getItemAt(i).getId() == pid) {
                patientBox.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < doctorBox.getItemCount(); i++) {
            if (doctorBox.getItemAt(i).getId() == did) {
                doctorBox.setSelectedIndex(i);
                break;
            }
        }
        dateField.setText(tableModel.getValueAt(row, 3).toString());
        timeField.setText(tableModel.getValueAt(row, 4).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        idField.setText("");
        dateField.setText(LocalDate.now().toString());
        timeField.setText("10:00:00");
        statusBox.setSelectedIndex(0);
        table.clearSelection();
    }
}

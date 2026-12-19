package dao;

import database.DBConnection;
import model.Appointment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for Appointment operations, including foreign-key validation.
 */
public class AppointmentDAO {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public void addAppointment(Appointment appt) throws SQLException {
        appt.validate();
        if (!patientDAO.exists(appt.getPatientId())) {
            throw new IllegalArgumentException("Selected patient record does not exist.");
        }
        if (!doctorDAO.exists(appt.getDoctorId())) {
            throw new IllegalArgumentException("Selected doctor record does not exist.");
        }
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appt.getPatientId());
            ps.setInt(2, appt.getDoctorId());
            ps.setString(3, appt.getAppointmentDate());
            ps.setString(4, appt.getAppointmentTime());
            ps.setString(5, appt.getStatus());
            ps.executeUpdate();
        }
    }

    public void updateAppointment(Appointment appt) throws SQLException {
        appt.validate();
        if (!patientDAO.exists(appt.getPatientId()) || !doctorDAO.exists(appt.getDoctorId())) {
            throw new IllegalArgumentException("Invalid patient or doctor record.");
        }
        String sql = "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, " +
                     "appointment_time = ?, status = ? WHERE appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appt.getPatientId());
            ps.setInt(2, appt.getDoctorId());
            ps.setString(3, appt.getAppointmentDate());
            ps.setString(4, appt.getAppointmentTime());
            ps.setString(5, appt.getStatus());
            ps.setInt(6, appt.getAppointmentId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int appointmentId, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        }
    }

    public ArrayList<Appointment> getAllAppointments() throws SQLException {
        ArrayList<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.appointment_id, a.patient_id, a.doctor_id, " +
                     "p.name AS patient_name, d.name AS doctor_name, d.consultation_fee, " +
                     "a.appointment_date, a.appointment_time, a.status " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.patient_id " +
                     "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                     "ORDER BY a.appointment_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Appointment appt = new Appointment(
                        rs.getInt("appointment_id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("status")
                );
                appt.setPatientName(rs.getString("patient_name"));
                appt.setDoctorName(rs.getString("doctor_name"));
                appt.setDoctorFee(rs.getDouble("consultation_fee"));
                list.add(appt);
            }
        }
        return list;
    }

    public int getAppointmentCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getCompletedAppointmentCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE status = 'Completed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

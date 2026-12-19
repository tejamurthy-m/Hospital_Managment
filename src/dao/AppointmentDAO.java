package dao;

import database.DBConnection;
import model.Appointment;
import service.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Data Access Object for Appointment booking, viewing, updating, and status management scoped per user.
 */
public class AppointmentDAO {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public boolean bookAppointment(Appointment appointment) throws SQLException {
        if (!patientDAO.existsById(appointment.getPatientId())) {
            throw new IllegalArgumentException("Selected patient does not exist in your records.");
        }
        if (!doctorDAO.existsById(appointment.getDoctorId())) {
            throw new IllegalArgumentException("Selected doctor does not exist in your records.");
        }

        String sql = "INSERT INTO appointments (user_id, patient_id, doctor_id, appointment_date, appointment_time, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setInt(2, appointment.getPatientId());
            ps.setInt(3, appointment.getDoctorId());
            ps.setDate(4, appointment.getAppointmentDate());
            ps.setString(5, appointment.getAppointmentTime());
            ps.setString(6, appointment.getStatus());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        appointment.setAppointmentId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public ArrayList<Appointment> getAllAppointments() throws SQLException {
        ArrayList<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.appointment_id, a.patient_id, a.doctor_id, "
                   + "p.name AS patient_name, d.name AS doctor_name, "
                   + "a.appointment_date, a.appointment_time, a.status "
                   + "FROM appointments a "
                   + "JOIN patients p ON a.patient_id = p.patient_id "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "WHERE a.user_id = ? "
                   + "ORDER BY a.appointment_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public ArrayList<Appointment> getUnbilledAppointments() throws SQLException {
        ArrayList<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.appointment_id, a.patient_id, a.doctor_id, "
                   + "p.name AS patient_name, d.name AS doctor_name, "
                   + "a.appointment_date, a.appointment_time, a.status "
                   + "FROM appointments a "
                   + "JOIN patients p ON a.patient_id = p.patient_id "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "WHERE a.user_id = ? AND a.status <> 'Cancelled' "
                   + "AND a.appointment_id NOT IN (SELECT appointment_id FROM bills) "
                   + "ORDER BY a.appointment_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateAppointment(Appointment appointment) throws SQLException {
        if (!patientDAO.existsById(appointment.getPatientId()) || !doctorDAO.existsById(appointment.getDoctorId())) {
            throw new IllegalArgumentException("Invalid patient or doctor record.");
        }
        String sql = "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, "
                   + "appointment_time = ?, status = ? WHERE appointment_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointment.getPatientId());
            ps.setInt(2, appointment.getDoctorId());
            ps.setDate(3, appointment.getAppointmentDate());
            ps.setString(4, appointment.getAppointmentTime());
            ps.setString(5, appointment.getStatus());
            ps.setInt(6, appointment.getAppointmentId());
            ps.setInt(7, UserSession.getCurrentUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int appointmentId, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);
            ps.setInt(3, UserSession.getCurrentUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public int getTotalAppointments() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int getCompletedAppointments() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND status = 'Completed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        return new Appointment(
                rs.getInt("appointment_id"),
                rs.getInt("patient_id"),
                rs.getInt("doctor_id"),
                rs.getString("patient_name"),
                rs.getString("doctor_name"),
                rs.getDate("appointment_date"),
                rs.getString("appointment_time"),
                rs.getString("status")
        );
    }
}

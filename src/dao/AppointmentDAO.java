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
        return getCountByStatus("Completed");
    }

    public int getCancelledAppointments() throws SQLException {
        return getCountByStatus("Cancelled");
    }

    public int getScheduledAppointments() throws SQLException {
        return getCountByStatus("Scheduled");
    }

    private int getCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int getTodaysAppointmentsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND appointment_date = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int getUpcomingAppointmentsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments "
                   + "WHERE user_id = ? AND appointment_date >= CURDATE() AND status = 'Scheduled'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public ArrayList<Appointment> getTodaysAppointments() throws SQLException {
        return getAppointmentsByFilter("Today", "");
    }

    /**
     * Filters appointments by status/date category and optional keyword (ID, patient, or doctor name).
     */
    public ArrayList<Appointment> getAppointmentsByFilter(String filter, String keyword) throws SQLException {
        ArrayList<Appointment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT a.appointment_id, a.patient_id, a.doctor_id, "
              + "p.name AS patient_name, d.name AS doctor_name, "
              + "a.appointment_date, a.appointment_time, a.status "
              + "FROM appointments a "
              + "JOIN patients p ON a.patient_id = p.patient_id "
              + "JOIN doctors d ON a.doctor_id = d.doctor_id "
              + "WHERE a.user_id = ? ");

        if ("Today".equals(filter)) {
            sql.append("AND a.appointment_date = CURDATE() ");
        } else if ("Upcoming".equals(filter)) {
            sql.append("AND a.appointment_date >= CURDATE() AND a.status = 'Scheduled' ");
        } else if ("Completed".equals(filter) || "Cancelled".equals(filter) || "Scheduled".equals(filter)) {
            sql.append("AND a.status = '").append(filter).append("' ");
        }

        String q = keyword != null ? keyword.trim() : "";
        boolean hasKeyword = !q.isEmpty();
        if (hasKeyword) {
            sql.append("AND (CAST(a.appointment_id AS CHAR) = ? OR p.name LIKE ? OR d.name LIKE ?) ");
        }
        sql.append("ORDER BY a.appointment_date DESC, a.appointment_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, UserSession.getCurrentUserId());
            if (hasKeyword) {
                String pattern = "%" + q + "%";
                ps.setString(2, q);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Returns visit history rows for a specific patient: [Date, Time, Doctor, Specialization, Status].
     */
    public ArrayList<Object[]> getPatientVisitHistory(int patientId) throws SQLException {
        ArrayList<Object[]> rows = new ArrayList<>();
        String sql = "SELECT a.appointment_date, a.appointment_time, d.name AS doctor_name, "
                   + "d.specialization, a.status "
                   + "FROM appointments a "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "WHERE a.user_id = ? AND a.patient_id = ? "
                   + "ORDER BY a.appointment_date DESC, a.appointment_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setInt(2, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getDate("appointment_date"),
                            rs.getString("appointment_time"),
                            rs.getString("doctor_name"),
                            rs.getString("specialization"),
                            rs.getString("status")
                    });
                }
            }
        }
        return rows;
    }

    /**
     * Returns doctor-wise appointment counts: [Doctor Name, Specialization, Total Visits, Completed Visits].
     */
    public ArrayList<Object[]> getDoctorAppointmentCounts() throws SQLException {
        ArrayList<Object[]> rows = new ArrayList<>();
        String sql = "SELECT d.name, d.specialization, COUNT(a.appointment_id) AS total_appts, "
                   + "SUM(CASE WHEN a.status = 'Completed' THEN 1 ELSE 0 END) AS completed_appts "
                   + "FROM doctors d "
                   + "LEFT JOIN appointments a ON d.doctor_id = a.doctor_id AND a.user_id = ? "
                   + "WHERE d.user_id = ? "
                   + "GROUP BY d.doctor_id, d.name, d.specialization "
                   + "ORDER BY total_appts DESC, d.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int uid = UserSession.getCurrentUserId();
            ps.setInt(1, uid);
            ps.setInt(2, uid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("name"),
                            rs.getString("specialization"),
                            rs.getInt("total_appts"),
                            rs.getInt("completed_appts")
                    });
                }
            }
        }
        return rows;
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

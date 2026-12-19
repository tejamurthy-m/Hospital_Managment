package dao;

import database.DBConnection;
import model.Doctor;
import service.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Data Access Object for Doctor CRUD, search (overloaded), and count operations scoped per user.
 */
public class DoctorDAO {

    public boolean addDoctor(Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctors (user_id, name, specialization, phone, consultation_fee) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setString(2, doctor.getName());
            ps.setString(3, doctor.getSpecialization());
            ps.setString(4, doctor.getPhone());
            ps.setDouble(5, doctor.getConsultationFee());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        doctor.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public ArrayList<Doctor> getAllDoctors() throws SQLException {
        ArrayList<Doctor> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialization, phone, consultation_fee "
                   + "FROM doctors WHERE user_id = ? ORDER BY doctor_id DESC";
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

    public boolean updateDoctor(Doctor doctor) throws SQLException {
        String sql = "UPDATE doctors SET name = ?, specialization = ?, phone = ?, consultation_fee = ? "
                   + "WHERE doctor_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getName());
            ps.setString(2, doctor.getSpecialization());
            ps.setString(3, doctor.getPhone());
            ps.setDouble(4, doctor.getConsultationFee());
            ps.setInt(5, doctor.getId());
            ps.setInt(6, UserSession.getCurrentUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteDoctor(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setInt(2, UserSession.getCurrentUserId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Method overloading: search doctors by exact ID. */
    public ArrayList<Doctor> searchDoctors(int doctorId) throws SQLException {
        ArrayList<Doctor> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialization, phone, consultation_fee "
                   + "FROM doctors WHERE doctor_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setInt(2, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Method overloading: search doctors by name or specialization. */
    public ArrayList<Doctor> searchDoctors(String keyword) throws SQLException {
        ArrayList<Doctor> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialization, phone, consultation_fee "
                   + "FROM doctors WHERE user_id = ? AND (name LIKE ? OR specialization LIKE ?) ORDER BY doctor_id DESC";
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsById(int doctorId) throws SQLException {
        String sql = "SELECT 1 FROM doctors WHERE doctor_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setInt(2, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int getTotalDoctors() throws SQLException {
        String sql = "SELECT COUNT(*) FROM doctors WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public ArrayList<String> getAllSpecializations() throws SQLException {
        ArrayList<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT specialization FROM doctors WHERE user_id = ? ORDER BY specialization";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("specialization"));
                }
            }
        }
        return list;
    }

    public ArrayList<Doctor> getDoctorsBySpecialization(String specialization) throws SQLException {
        ArrayList<Doctor> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialization, phone, consultation_fee "
                   + "FROM doctors WHERE user_id = ? AND specialization = ? ORDER BY doctor_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setString(2, specialization);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        return new Doctor(
                rs.getInt("doctor_id"),
                rs.getString("name"),
                rs.getString("specialization"),
                rs.getString("phone"),
                rs.getDouble("consultation_fee")
        );
    }
}

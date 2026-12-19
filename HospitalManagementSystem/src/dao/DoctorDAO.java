package dao;

import database.DBConnection;
import model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for CRUD and search operations on the doctors table.
 */
public class DoctorDAO {

    public void addDoctor(Doctor doctor) throws SQLException {
        doctor.validate();
        String sql = "INSERT INTO doctors (name, specialization, phone, consultation_fee) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getName());
            ps.setString(2, doctor.getSpecialization());
            ps.setString(3, doctor.getPhone());
            ps.setDouble(4, doctor.getConsultationFee());
            ps.executeUpdate();
        }
    }

    public void updateDoctor(Doctor doctor) throws SQLException {
        doctor.validate();
        String sql = "UPDATE doctors SET name = ?, specialization = ?, phone = ?, consultation_fee = ? WHERE doctor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getName());
            ps.setString(2, doctor.getSpecialization());
            ps.setString(3, doctor.getPhone());
            ps.setDouble(4, doctor.getConsultationFee());
            ps.setInt(5, doctor.getId());
            ps.executeUpdate();
        }
    }

    public void deleteDoctor(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.executeUpdate();
        }
    }

    public ArrayList<Doctor> getAllDoctors() throws SQLException {
        ArrayList<Doctor> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialization, phone, consultation_fee FROM doctors ORDER BY doctor_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public ArrayList<Doctor> searchDoctors(String keyword) throws SQLException {
        ArrayList<Doctor> list = new ArrayList<>();
        String trimmed = (keyword == null) ? "" : keyword.trim();
        String like = "%" + trimmed.toLowerCase() + "%";
        String sql = "SELECT doctor_id, name, specialization, phone, consultation_fee " +
                     "FROM doctors WHERE CAST(doctor_id AS CHAR) = ? OR LOWER(name) LIKE ? OR LOWER(specialization) LIKE ? " +
                     "ORDER BY doctor_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmed);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean exists(int doctorId) throws SQLException {
        String sql = "SELECT 1 FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int getDoctorCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM doctors";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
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

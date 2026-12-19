package dao;

import database.DBConnection;
import model.Patient;
import service.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Data Access Object for Patient CRUD, search (overloaded), and count operations scoped per user.
 */
public class PatientDAO {

    public boolean addPatient(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (user_id, name, age, gender, phone, address, disease) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setString(2, patient.getName());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getGender());
            ps.setString(5, patient.getPhone());
            ps.setString(6, patient.getAddress());
            ps.setString(7, patient.getDisease());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        patient.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public ArrayList<Patient> getAllPatients() throws SQLException {
        ArrayList<Patient> list = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, gender, phone, address, disease "
                   + "FROM patients WHERE user_id = ? ORDER BY patient_id DESC";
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

    public boolean updatePatient(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET name = ?, age = ?, gender = ?, phone = ?, address = ?, disease = ? "
                   + "WHERE patient_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAddress());
            ps.setString(6, patient.getDisease());
            ps.setInt(7, patient.getId());
            ps.setInt(8, UserSession.getCurrentUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePatient(int patientId) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, UserSession.getCurrentUserId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Method overloading: search patients by exact ID. */
    public ArrayList<Patient> searchPatients(int patientId) throws SQLException {
        ArrayList<Patient> list = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, gender, phone, address, disease "
                   + "FROM patients WHERE patient_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Method overloading: search patients by name or complaint keyword. */
    public ArrayList<Patient> searchPatients(String keyword) throws SQLException {
        ArrayList<Patient> list = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, gender, phone, address, disease "
                   + "FROM patients WHERE user_id = ? AND (name LIKE ? OR disease LIKE ?) ORDER BY patient_id DESC";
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

    public boolean existsById(int patientId) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE patient_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int getTotalPatients() throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public ArrayList<Patient> getRecentPatients(int limit) throws SQLException {
        ArrayList<Patient> list = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, gender, phone, address, disease "
                   + "FROM patients WHERE user_id = ? ORDER BY patient_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getInt("patient_id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("disease")
        );
    }
}

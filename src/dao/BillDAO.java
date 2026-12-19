package dao;

import database.DBConnection;
import model.Bill;
import service.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Data Access Object for Billing operations scoped per user.
 */
public class BillDAO {

    public boolean createBillWithAppointmentCompletion(Bill bill) throws SQLException {
        String checkSql = "SELECT 1 FROM bills WHERE appointment_id = ?";
        String insertBillSql = "INSERT INTO bills (user_id, patient_id, appointment_id, consultation_fee, "
                             + "additional_charges, total_amount, bill_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateApptSql = "UPDATE appointments SET status = 'Completed' WHERE appointment_id = ? AND user_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, bill.getAppointmentId());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("A bill already exists for Appointment #" + bill.getAppointmentId());
                    }
                }
            }

            try (PreparedStatement billPs = conn.prepareStatement(insertBillSql, Statement.RETURN_GENERATED_KEYS)) {
                billPs.setInt(1, UserSession.getCurrentUserId());
                billPs.setInt(2, bill.getPatientId());
                billPs.setInt(3, bill.getAppointmentId());
                billPs.setDouble(4, bill.getConsultationFee());
                billPs.setDouble(5, bill.getAdditionalCharges());
                billPs.setDouble(6, bill.getTotalAmount());
                billPs.setDate(7, bill.getBillDate());
                billPs.executeUpdate();

                try (ResultSet keys = billPs.getGeneratedKeys()) {
                    if (keys.next()) {
                        bill.setBillId(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement apptPs = conn.prepareStatement(updateApptSql)) {
                apptPs.setInt(1, bill.getAppointmentId());
                apptPs.setInt(2, UserSession.getCurrentUserId());
                apptPs.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public ArrayList<Bill> getAllBills() throws SQLException {
        ArrayList<Bill> list = new ArrayList<>();
        String sql = "SELECT b.bill_id, b.patient_id, b.appointment_id, "
                   + "p.name AS patient_name, d.name AS doctor_name, "
                   + "b.consultation_fee, b.additional_charges, b.total_amount, b.bill_date "
                   + "FROM bills b "
                   + "JOIN patients p ON b.patient_id = p.patient_id "
                   + "JOIN appointments a ON b.appointment_id = a.appointment_id "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "WHERE b.user_id = ? "
                   + "ORDER BY b.bill_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bill bill = new Bill(
                            rs.getInt("patient_id"),
                            rs.getInt("appointment_id"),
                            rs.getDouble("consultation_fee"),
                            rs.getDouble("additional_charges"),
                            rs.getDouble("total_amount"),
                            rs.getDate("bill_date")
                    );
                    bill.setBillId(rs.getInt("bill_id"));
                    bill.setPatientName(rs.getString("patient_name"));
                    bill.setDoctorName(rs.getString("doctor_name"));
                    list.add(bill);
                }
            }
        }
        return list;
    }

    public double getConsultationFeeForAppointment(int appointmentId) throws SQLException {
        String sql = "SELECT d.consultation_fee FROM appointments a "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "WHERE a.appointment_id = ? AND a.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            ps.setInt(2, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("consultation_fee");
                }
            }
        }
        return 0.0;
    }

    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }
}

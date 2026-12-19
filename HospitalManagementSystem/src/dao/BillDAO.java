package dao;

import database.DBConnection;
import model.Bill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data Access Object for Bills, using JDBC transactions when saving a bill
 * and updating the associated appointment status together.
 */
public class BillDAO {

    public void createBillAndCompleteAppointment(Bill bill) throws SQLException {
        bill.validate();
        String insertBillSql =
                "INSERT INTO bills (patient_id, appointment_id, consultation_fee, additional_charges, total_amount, bill_date) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        String updateApptSql =
                "UPDATE appointments SET status = 'Completed' WHERE appointment_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start JDBC Transaction

            try (PreparedStatement psBill = conn.prepareStatement(insertBillSql)) {
                psBill.setInt(1, bill.getPatientId());
                psBill.setInt(2, bill.getAppointmentId());
                psBill.setDouble(3, bill.getConsultationFee());
                psBill.setDouble(4, bill.getAdditionalCharges());
                psBill.setDouble(5, bill.getTotalAmount());
                psBill.setString(6, bill.getBillDate());
                psBill.executeUpdate();
            }

            try (PreparedStatement psAppt = conn.prepareStatement(updateApptSql)) {
                psAppt.setInt(1, bill.getAppointmentId());
                psAppt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException ex) {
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
        String sql = "SELECT b.bill_id, b.patient_id, b.appointment_id, " +
                     "p.name AS patient_name, d.name AS doctor_name, " +
                     "b.consultation_fee, b.additional_charges, b.total_amount, b.bill_date " +
                     "FROM bills b " +
                     "JOIN patients p ON b.patient_id = p.patient_id " +
                     "JOIN appointments a ON b.appointment_id = a.appointment_id " +
                     "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                     "ORDER BY b.bill_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Bill bill = new Bill(
                        rs.getInt("bill_id"),
                        rs.getInt("patient_id"),
                        rs.getInt("appointment_id"),
                        rs.getDouble("consultation_fee"),
                        rs.getDouble("additional_charges"),
                        rs.getDouble("total_amount"),
                        rs.getString("bill_date")
                );
                bill.setPatientName(rs.getString("patient_name"));
                bill.setDoctorName(rs.getString("doctor_name"));
                list.add(bill);
            }
        }
        return list;
    }

    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM bills";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}

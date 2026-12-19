package service;

import dao.BillDAO;
import model.Bill;

import java.sql.SQLException;

/**
 * Business logic for billing calculations, bill persistence, and receipt formatting.
 * Demonstrates Method Overloading (calculateTotal).
 */
public class BillingService {

    private final BillDAO billDAO = new BillDAO();

    public double calculateTotal(double consultationFee, double additionalCharges) {
        if (consultationFee < 0 || additionalCharges < 0) {
            throw new IllegalArgumentException("Fees and charges cannot be negative.");
        }
        return consultationFee + additionalCharges;
    }

    /**
     * Overloaded method supporting an optional discount amount.
     */
    public double calculateTotal(double consultationFee, double additionalCharges, double discount) {
        double subtotal = calculateTotal(consultationFee, additionalCharges);
        if (discount < 0 || discount > subtotal) {
            throw new IllegalArgumentException("Invalid discount amount.");
        }
        return subtotal - discount;
    }

    public void generateBill(Bill bill) throws SQLException {
        bill.setTotalAmount(calculateTotal(bill.getConsultationFee(), bill.getAdditionalCharges()));
        billDAO.createBillAndCompleteAppointment(bill);
    }

    public String formatBillSummary(Bill bill) {
        return "============================================\n" +
               "          CITY CARE HOSPITAL - BILL         \n" +
               "============================================\n" +
               String.format("Bill ID         : %s\n", bill.getBillId() > 0 ? bill.getBillId() : "NEW") +
               String.format("Bill Date       : %s\n", bill.getBillDate()) +
               String.format("Appointment ID  : %d\n", bill.getAppointmentId()) +
               String.format("Patient         : %s\n", bill.getPatientName() != null ? bill.getPatientName() : ("#" + bill.getPatientId())) +
               String.format("Doctor          : %s\n", bill.getDoctorName() != null ? bill.getDoctorName() : "-") +
               "--------------------------------------------\n" +
               String.format("Consultation Fee   : Rs. %10.2f\n", bill.getConsultationFee()) +
               String.format("Additional Charges : Rs. %10.2f\n", bill.getAdditionalCharges()) +
               "--------------------------------------------\n" +
               String.format("TOTAL AMOUNT       : Rs. %10.2f\n", bill.getTotalAmount()) +
               "============================================\n" +
               "       Thank you! Wishing you good health.  \n";
    }
}

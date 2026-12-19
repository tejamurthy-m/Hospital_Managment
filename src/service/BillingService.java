package service;

import dao.BillDAO;
import model.Appointment;
import model.Bill;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Business logic for billing calculations and bill generation.
 */
public class BillingService {

    private final BillDAO billDAO = new BillDAO();

    public double calculateTotal(double consultationFee, double additionalCharges) {
        if (consultationFee < 0 || additionalCharges < 0) {
            throw new IllegalArgumentException("Fees and charges cannot be negative.");
        }
        return consultationFee + additionalCharges;
    }

    public Bill generateBill(Appointment appointment, double consultationFee, double additionalCharges)
            throws SQLException {
        if (appointment == null) {
            throw new IllegalArgumentException("Please select an appointment to bill.");
        }
        double total = calculateTotal(consultationFee, additionalCharges);
        Bill bill = new Bill(
                appointment.getPatientId(),
                appointment.getAppointmentId(),
                consultationFee,
                additionalCharges,
                total,
                Date.valueOf(LocalDate.now())
        );
        bill.setPatientName(appointment.getPatientName());
        bill.setDoctorName(appointment.getDoctorName());

        billDAO.createBillWithAppointmentCompletion(bill);
        return bill;
    }
}

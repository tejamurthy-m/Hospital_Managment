package model;

import java.sql.Date;

/**
 * Bill entity representing a patient's invoice for an appointment.
 */
public class Bill implements Displayable {

    private int billId;
    private int patientId;
    private int appointmentId;
    private String patientName;
    private String doctorName;
    private double consultationFee;
    private double additionalCharges;
    private double totalAmount;
    private Date billDate;

    /** Default constructor. */
    public Bill() {
    }

    /** Parameterized constructor for creating a new bill. */
    public Bill(int patientId, int appointmentId, double consultationFee,
                double additionalCharges, double totalAmount, Date billDate) {
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        setConsultationFee(consultationFee);
        setAdditionalCharges(additionalCharges);
        setTotalAmount(totalAmount);
        this.billDate = billDate;
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.consultationFee = consultationFee;
    }

    public double getAdditionalCharges() {
        return additionalCharges;
    }

    public void setAdditionalCharges(double additionalCharges) {
        if (additionalCharges < 0) {
            throw new IllegalArgumentException("Additional charges cannot be negative.");
        }
        this.additionalCharges = additionalCharges;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative.");
        }
        this.totalAmount = totalAmount;
    }

    public Date getBillDate() {
        return billDate;
    }

    public void setBillDate(Date billDate) {
        this.billDate = billDate;
    }

    @Override
    public String toSummaryText() {
        return "==========================================\n"
             + "        HOSPITAL BILL RECEIPT             \n"
             + "==========================================\n"
             + "Bill ID           : #" + billId + "\n"
             + "Bill Date         : " + billDate + "\n"
             + "Appointment ID    : #" + appointmentId + "\n"
             + "Patient           : " + (patientName != null ? patientName : "ID " + patientId) + "\n"
             + "Doctor            : " + (doctorName != null ? doctorName : "N/A") + "\n"
             + "------------------------------------------\n"
             + String.format("Consultation Fee  : Rs. %.2f%n", consultationFee)
             + String.format("Additional Charges: Rs. %.2f%n", additionalCharges)
             + "------------------------------------------\n"
             + String.format("TOTAL AMOUNT      : Rs. %.2f%n", totalAmount)
             + "==========================================\n"
             + "       Thank you! Get well soon.          \n";
    }
}

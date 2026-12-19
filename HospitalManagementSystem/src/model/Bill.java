package model;

/**
 * Bill entity representing an invoice for a patient's appointment.
 */
public class Bill implements Validatable {
    private int billId;
    private int patientId;
    private int appointmentId;
    private String patientName;
    private String doctorName;
    private double consultationFee;
    private double additionalCharges;
    private double totalAmount;
    private String billDate; // YYYY-MM-DD

    public Bill() {
    }

    public Bill(int billId, int patientId, int appointmentId,
                double consultationFee, double additionalCharges, double totalAmount, String billDate) {
        this.billId = billId;
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.consultationFee = consultationFee;
        this.additionalCharges = additionalCharges;
        this.totalAmount = totalAmount;
        setBillDate(billDate);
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
        this.consultationFee = consultationFee;
    }

    public double getAdditionalCharges() {
        return additionalCharges;
    }

    public void setAdditionalCharges(double additionalCharges) {
        this.additionalCharges = additionalCharges;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getBillDate() {
        return billDate;
    }

    public void setBillDate(String billDate) {
        this.billDate = (billDate == null) ? "" : billDate.trim();
    }

    @Override
    public void validate() {
        if (patientId <= 0 || appointmentId <= 0) {
            throw new IllegalArgumentException("Valid patient and appointment must be selected.");
        }
        if (consultationFee < 0 || additionalCharges < 0) {
            throw new IllegalArgumentException("Fees and charges cannot be negative.");
        }
        if (!billDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Bill date must be in YYYY-MM-DD format.");
        }
    }
}

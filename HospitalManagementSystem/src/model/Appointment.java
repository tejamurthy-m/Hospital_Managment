package model;

/**
 * Appointment entity linking a Patient and a Doctor.
 */
public class Appointment implements Validatable {
    private int appointmentId;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private double doctorFee;
    private String appointmentDate; // YYYY-MM-DD
    private String appointmentTime; // HH:MM:SS or HH:MM
    private String status;          // Scheduled, Completed, Cancelled

    public Appointment() {
    }

    public Appointment(int appointmentId, int patientId, int doctorId,
                       String appointmentDate, String appointmentTime, String status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        setAppointmentDate(appointmentDate);
        setAppointmentTime(appointmentTime);
        setStatus(status);
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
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

    public double getDoctorFee() {
        return doctorFee;
    }

    public void setDoctorFee(double doctorFee) {
        this.doctorFee = doctorFee;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = (appointmentDate == null) ? "" : appointmentDate.trim();
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = (appointmentTime == null) ? "" : appointmentTime.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status == null) ? "Scheduled" : status.trim();
    }

    @Override
    public void validate() {
        if (patientId <= 0) {
            throw new IllegalArgumentException("Please select a valid patient.");
        }
        if (doctorId <= 0) {
            throw new IllegalArgumentException("Please select a valid doctor.");
        }
        if (!appointmentDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Appointment date must be in YYYY-MM-DD format.");
        }
        if (!appointmentTime.matches("\\d{2}:\\d{2}(:\\d{2})?")) {
            throw new IllegalArgumentException("Appointment time must be in HH:MM or HH:MM:SS format.");
        }
        if (!status.equals("Scheduled") && !status.equals("Completed") && !status.equals("Cancelled")) {
            throw new IllegalArgumentException("Status must be Scheduled, Completed, or Cancelled.");
        }
    }

    @Override
    public String toString() {
        String p = (patientName != null) ? patientName : ("Patient #" + patientId);
        String d = (doctorName != null) ? doctorName : ("Doctor #" + doctorId);
        return "Appt #" + appointmentId + " | " + p + " -> " + d + " (" + appointmentDate + ")";
    }
}

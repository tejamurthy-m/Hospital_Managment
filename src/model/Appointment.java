package model;

import java.sql.Date;

/**
 * Appointment entity linking a Patient and a Doctor.
 */
public class Appointment implements Displayable {

    private int appointmentId;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private Date appointmentDate;
    private String appointmentTime;
    private String status;

    /** Default constructor. */
    public Appointment() {
    }

    /** Parameterized constructor for booking a new appointment. */
    public Appointment(int patientId, int doctorId, Date appointmentDate, String appointmentTime, String status) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        setAppointmentTime(appointmentTime);
        setStatus(status);
    }

    /** Full parameterized constructor for records loaded from MySQL. */
    public Appointment(int appointmentId, int patientId, int doctorId, String patientName,
                       String doctorName, Date appointmentDate, String appointmentTime, String status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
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
        if (patientId <= 0) {
            throw new IllegalArgumentException("Valid patient must be selected.");
        }
        this.patientId = patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        if (doctorId <= 0) {
            throw new IllegalArgumentException("Valid doctor must be selected.");
        }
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

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Date appointmentDate) {
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date cannot be empty.");
        }
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        if (appointmentTime == null || appointmentTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment time cannot be empty.");
        }
        this.appointmentTime = appointmentTime.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || (!status.equals("Scheduled") && !status.equals("Completed") && !status.equals("Cancelled"))) {
            throw new IllegalArgumentException("Status must be Scheduled, Completed, or Cancelled.");
        }
        this.status = status;
    }

    @Override
    public String toSummaryText() {
        return "Appointment #" + appointmentId + " | Patient: " + patientName
                + " | Doctor: " + doctorName + " | " + appointmentDate + " " + appointmentTime
                + " [" + status + "]";
    }

    @Override
    public String toString() {
        return "Appt #" + appointmentId + " - " + patientName + " with " + doctorName + " (" + appointmentDate + ")";
    }
}

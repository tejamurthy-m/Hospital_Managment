package model;

/**
 * Doctor entity extending Person.
 * Demonstrates Inheritance, Encapsulation with validation, and Polymorphism.
 */
public class Doctor extends Person {

    private String specialization;
    private double consultationFee;

    /** Default constructor. */
    public Doctor() {
        super();
    }

    /** Parameterized constructor without ID (for adding a new doctor). */
    public Doctor(String name, String specialization, String phone, double consultationFee) {
        this(0, name, specialization, phone, consultationFee);
    }

    /** Full parameterized constructor (for records loaded from MySQL). */
    public Doctor(int id, String name, String specialization, String phone, double consultationFee) {
        super(id, name, phone);
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }
        this.specialization = specialization.trim();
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

    @Override
    public String getRole() {
        return "Doctor";
    }

    @Override
    public String getDetailsSummary() {
        return "Specialization: " + specialization + ", Fee: Rs. " + String.format("%.2f", consultationFee);
    }

    @Override
    public String toString() {
        return getId() + " - " + getName() + " (" + specialization + ")";
    }
}

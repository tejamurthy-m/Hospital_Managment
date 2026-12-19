package model;

/**
 * Doctor entity extending Person.
 * Demonstrates Inheritance, Encapsulation, Polymorphism, and Interface implementation.
 */
public class Doctor extends Person implements Validatable {
    private String specialization;
    private double consultationFee;

    public Doctor() {
        super();
    }

    public Doctor(int id, String name, String specialization, String phone, double consultationFee) {
        super(id, name, phone);
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = (specialization == null) ? "" : specialization.trim();
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    @Override
    public void validate() {
        validateBaseFields();
        if (specialization.isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
    }

    @Override
    public String getRoleSummary() {
        return "Doctor: " + getName() + " (" + specialization + ", Fee: " + consultationFee + ")";
    }

    @Override
    public String toString() {
        return getId() + " - " + getName() + " (" + specialization + ")";
    }
}

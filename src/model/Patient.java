package model;

/**
 * Patient entity extending Person.
 * Demonstrates Inheritance, Encapsulation with validation, and Polymorphism.
 */
public class Patient extends Person {

    private int age;
    private String gender;
    private String address;
    private String disease;

    /** Default constructor. */
    public Patient() {
        super();
    }

    /** Parameterized constructor without ID (for new patient registration). */
    public Patient(String name, int age, String gender, String phone, String address, String disease) {
        this(0, name, age, gender, phone, address, disease);
    }

    /** Full parameterized constructor (for records loaded from MySQL). */
    public Patient(int id, String name, int age, String gender, String phone, String address, String disease) {
        super(id, name, phone);
        setAge(age);
        setGender(gender);
        setAddress(address);
        setDisease(disease);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age <= 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 1 and 130.");
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        if (gender == null || gender.trim().isEmpty()) {
            throw new IllegalArgumentException("Gender must be selected.");
        }
        this.gender = gender.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty.");
        }
        this.address = address.trim();
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        if (disease == null || disease.trim().isEmpty()) {
            throw new IllegalArgumentException("Medical complaint cannot be empty.");
        }
        this.disease = disease.trim();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    @Override
    public String getDetailsSummary() {
        return "Age: " + age + ", Gender: " + gender + ", Complaint: " + disease;
    }

    @Override
    public String toString() {
        return getId() + " - " + getName();
    }
}

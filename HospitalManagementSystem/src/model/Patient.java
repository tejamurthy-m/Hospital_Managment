package model;

/**
 * Patient entity extending Person.
 * Demonstrates Inheritance, Encapsulation, Polymorphism, and Interface implementation.
 */
public class Patient extends Person implements Validatable {
    private int age;
    private String gender;
    private String address;
    private String disease;

    public Patient() {
        super();
    }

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
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = (gender == null) ? "" : gender.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = (address == null) ? "" : address.trim();
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = (disease == null) ? "" : disease.trim();
    }

    @Override
    public void validate() {
        validateBaseFields();
        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        }
        if (gender.isEmpty()) {
            throw new IllegalArgumentException("Gender must be selected.");
        }
        if (address.isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty.");
        }
        if (disease.isEmpty()) {
            throw new IllegalArgumentException("Medical complaint / disease cannot be empty.");
        }
    }

    @Override
    public String getRoleSummary() {
        return "Patient: " + getName() + " (Age " + age + ", " + disease + ")";
    }

    @Override
    public String toString() {
        return getId() + " - " + getName();
    }
}

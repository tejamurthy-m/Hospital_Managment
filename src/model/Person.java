package model;

/**
 * Abstract base class representing a person in the hospital system.
 * Demonstrates Abstraction, Encapsulation, Constructors, and Inheritance.
 */
public abstract class Person implements Displayable {

    private int id;
    private String name;
    private String phone;

    /** Default constructor. */
    public Person() {
    }

    /** Parameterized constructor for creating a person with validated fields. */
    public Person(int id, String name, String phone) {
        this.id = id;
        setName(name);
        setPhone(phone);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.trim().matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
        this.phone = phone.trim();
    }

    /**
     * Returns the role of the person (e.g., "Patient", "Doctor").
     * Subclasses must override this method (Polymorphism).
     */
    public abstract String getRole();

    /**
     * Returns a concise one-line detail summary.
     * Subclasses must override this method (Polymorphism).
     */
    public abstract String getDetailsSummary();

    @Override
    public String toSummaryText() {
        return getRole() + " [ID=" + id + ", Name=" + name + ", Phone=" + phone + "] - " + getDetailsSummary();
    }
}

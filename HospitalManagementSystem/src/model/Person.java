package model;

/**
 * Abstract base class representing a person in the hospital system.
 * Demonstrates Abstraction and Encapsulation; extended by Patient and Doctor.
 */
public abstract class Person {
    private int id;
    private String name;
    private String phone;

    public Person() {
    }

    public Person(int id, String name, String phone) {
        setId(id);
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
        this.name = (name == null) ? "" : name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = (phone == null) ? "" : phone.trim();
    }

    /**
     * Polymorphic method overridden by subclasses to describe their role.
     *
     * @return formatted role summary
     */
    public abstract String getRoleSummary();

    protected void validateBaseFields() {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
    }
}

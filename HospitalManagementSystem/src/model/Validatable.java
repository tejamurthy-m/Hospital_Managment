package model;

/**
 * Interface defining a contract for validating model entities before database persistence.
 */
public interface Validatable {
    /**
     * Validates all required fields and business constraints.
     *
     * @throws IllegalArgumentException if any field is invalid
     */
    void validate();
}

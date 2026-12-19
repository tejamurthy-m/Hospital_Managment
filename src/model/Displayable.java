package model;

/**
 * Common contract for domain entities that can render a formatted text summary
 * (used for previews, dialogs, and printable receipts).
 */
public interface Displayable {

    /**
     * Returns a human-readable summary of this record.
     *
     * @return formatted summary text
     */
    String toSummaryText();
}

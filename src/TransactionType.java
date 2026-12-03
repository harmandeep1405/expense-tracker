/**
 * The two kinds of financial transaction the tracker supports.
 */
public enum TransactionType {
    INCOME("Income"),
    EXPENSE("Expense");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Converts text such as "income" or "EXPENSE" to the matching type. */
    public static TransactionType fromString(String text) {
        if (text != null) {
            for (TransactionType type : values()) {
                if (type.label.equalsIgnoreCase(text.trim())) {
                    return type;
                }
            }
        }
        throw new IllegalArgumentException("Type must be Income or Expense, but was: " + text);
    }
}

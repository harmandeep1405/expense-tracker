import java.time.LocalDate;

/**
 * Stores the details of one income or expense transaction.
 * Every setter validates its value, so a Transaction can never hold invalid data.
 */
public final class Transaction {
    private int transactionId;
    private TransactionType transactionType;
    private double amount;
    private String category;
    private String description;
    private LocalDate date;

    public Transaction(int transactionId, TransactionType transactionType, double amount,
                       String category, String description, LocalDate date) {
        setTransactionId(transactionId);
        setTransactionType(transactionType);
        setAmount(amount);
        setCategory(category);
        setDescription(description);
        setDate(date);
    }

    // ---------- getters ----------
    public int getTransactionId() { return transactionId; }
    public TransactionType getTransactionType() { return transactionType; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }

    // ---------- setters with validation ----------
    public void setTransactionId(int transactionId) {
        if (transactionId <= 0) {
            throw new IllegalArgumentException("Transaction ID must be positive.");
        }
        this.transactionId = transactionId;
    }

    public void setTransactionType(TransactionType transactionType) {
        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        this.transactionType = transactionType;
    }

    public void setAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        this.amount = amount;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        this.description = description.trim();
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        this.date = date;
    }

    // ---------- display ----------
    /** Prints every field on its own line (used before updating or deleting). */
    public void displayDetails() {
        System.out.println("  Transaction ID : " + transactionId);
        System.out.println("  Type           : " + transactionType.getLabel());
        System.out.println("  Amount         : " + Utils.money(amount));
        System.out.println("  Category       : " + category);
        System.out.println("  Description    : " + description);
        System.out.println("  Date           : " + Utils.formatDate(date));
    }

    /** Column headings for the transaction table. */
    public static String tableHeader() {
        return String.format("%-5s %-9s %-12s %-15s %12s  %s",
                "ID", "Type", "Date", "Category", "Amount", "Description")
                + "\n" + "-".repeat(84);
    }

    /** One row of the transaction table. */
    public String toTableRow() {
        return String.format("%-5d %-9s %-12s %-15s %12s  %s",
                transactionId, transactionType.getLabel(), Utils.formatDate(date),
                category, Utils.money(amount), Utils.truncate(description, 30));
    }
}

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * A recurring expense (rent, subscriptions, bills) that is charged on the same day every month.
 */
public class RecurringTransaction {
    private final String description;
    private final String category;
    private final double amount;
    private final int dayOfMonth;

    public RecurringTransaction(String description, String category, double amount, int dayOfMonth) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (dayOfMonth < 1 || dayOfMonth > 31) {
            throw new IllegalArgumentException("Day of month must be between 1 and 31.");
        }
        this.description = description.trim();
        this.category = category.trim();
        this.amount = amount;
        this.dayOfMonth = dayOfMonth;
    }

    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public int getDayOfMonth() { return dayOfMonth; }

    /** The charge date in a given month. Day 31 becomes the last day of shorter months. */
    public LocalDate dateFor(int month, int year) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return yearMonth.atDay(Math.min(dayOfMonth, yearMonth.lengthOfMonth()));
    }
}

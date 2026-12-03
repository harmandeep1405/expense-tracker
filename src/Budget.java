/**
 * A spending budget for one month of one year.
 */
public final class Budget {
    private static final double WARNING_PERCENT = 80.0;

    private double monthlyBudget;
    private int month;
    private int year;

    public Budget(int month, int year, double monthlyBudget) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12.");
        }
        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 1900 and 2100.");
        }
        this.month = month;
        this.year = year;
        setBudget(monthlyBudget);
    }

    public double getMonthlyBudget() { return monthlyBudget; }
    public int getMonth() { return month; }
    public int getYear() { return year; }

    /** Sets (or changes) the budget amount. The amount must be greater than zero. */
    public void setBudget(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Budget must be greater than zero.");
        }
        this.monthlyBudget = amount;
    }

    /** Money left to spend. A negative result means the budget has been exceeded. */
    public double calculateRemainingBudget(double totalSpent) {
        return monthlyBudget - totalSpent;
    }

    /** Percentage of the budget already spent. */
    public double calculateBudgetPercentage(double totalSpent) {
        return totalSpent / monthlyBudget * 100;
    }

    /** True once spending reaches 80% of the budget (this includes going over budget). */
    public boolean needsAttention(double totalSpent) {
        return calculateBudgetPercentage(totalSpent) >= WARNING_PERCENT;
    }

    /** Returns a message describing where spending stands against the budget. */
    public String checkBudgetStatus(double totalSpent) {
        if (totalSpent > monthlyBudget) {
            return "ALERT: Monthly budget exceeded by " + Utils.money(totalSpent - monthlyBudget) + "!";
        }
        if (needsAttention(totalSpent)) {
            return "WARNING: You have used " + Utils.percent(calculateBudgetPercentage(totalSpent))
                    + " of your monthly budget.";
        }
        return "On track: spending is within budget.";
    }
}

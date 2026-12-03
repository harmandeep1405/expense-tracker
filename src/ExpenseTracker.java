import java.time.LocalDate;
import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Manages all transactions, budgets and recurring expenses.
 * Transactions are stored in a plain array (no ArrayList), as the project requires.
 */
public class ExpenseTracker {

    public static final int MAX_TRANSACTIONS = 100;
    public static final int MAX_BUDGETS = 36;
    public static final int MAX_RECURRING = 20;

    public static final String[] CATEGORIES =
            {"Food", "Transportation", "Rent", "Entertainment", "Shopping", "Salary", "Other"};

    public static final int SORT_ID = 1;
    public static final int SORT_DATE = 2;
    public static final int SORT_AMOUNT = 3;

    private final Transaction[] transactions = new Transaction[MAX_TRANSACTIONS];
    private int count = 0;      // how many slots of the array are in use
    private int nextId = 1;     // IDs are never reused, even after a delete

    private final Budget[] budgets = new Budget[MAX_BUDGETS];
    private int budgetCount = 0;

    private final RecurringTransaction[] recurring = new RecurringTransaction[MAX_RECURRING];
    private int recurringCount = 0;

    public int getCount() { return count; }
    public boolean isFull() { return count >= MAX_TRANSACTIONS; }
    public int getRecurringCount() { return recurringCount; }

    /** Returns the official spelling of a category (case-insensitive), or null if it is not valid. */
    public static String normalizeCategory(String category) {
        if (category == null) {
            return null;
        }
        String text = category.trim();
        for (String valid : CATEGORIES) {
            if (valid.equalsIgnoreCase(text)) {
                return valid;
            }
        }
        return null;
    }

    // =====================================================================
    // Add / update / delete
    // =====================================================================

    /** Adds a transaction with an automatically generated ID. */
    public Transaction addTransaction(TransactionType type, double amount, String category,
                                      String description, LocalDate date) {
        if (isFull()) {
            throw new IllegalStateException("Storage is full (maximum " + MAX_TRANSACTIONS + " transactions).");
        }
        String validCategory = normalizeCategory(category);
        if (validCategory == null) {
            throw new IllegalArgumentException("Unknown category: " + category);
        }
        Transaction transaction = new Transaction(nextId, type, amount, validCategory, description, date);
        transactions[count] = transaction;
        count++;
        nextId++;
        return transaction;
    }

    /** Replaces the editable fields of an existing transaction. The type cannot be changed. */
    public void updateTransaction(int id, double amount, String category, String description, LocalDate date) {
        int index = findIndexById(id);
        if (index == -1) {
            throw new IllegalArgumentException("Transaction " + id + " does not exist.");
        }
        String validCategory = normalizeCategory(category);
        if (validCategory == null) {
            throw new IllegalArgumentException("Unknown category: " + category);
        }
        // The new object is built first. If any value is invalid the constructor throws,
        // and the old record stays exactly as it was.
        Transaction old = transactions[index];
        transactions[index] = new Transaction(id, old.getTransactionType(), amount, validCategory, description, date);
    }

    /** Deletes by ID and shifts later elements left so the array has no gaps. */
    public boolean deleteTransaction(int id) {
        int index = findIndexById(id);
        if (index == -1) {
            return false;
        }
        for (int i = index; i < count - 1; i++) {
            transactions[i] = transactions[i + 1];
        }
        transactions[count - 1] = null;
        count--;
        return true;
    }

    // =====================================================================
    // Searching
    // =====================================================================

    private int findIndexById(int id) {
        for (int i = 0; i < count; i++) {
            if (transactions[i].getTransactionId() == id) {
                return i;
            }
        }
        return -1;
    }

    /** Returns the transaction with this ID, or null if there is none. */
    public Transaction searchTransaction(int id) {
        int index = findIndexById(id);
        return index == -1 ? null : transactions[index];
    }

    public Transaction[] searchByCategory(String category) {
        return filter(t -> t.getCategory().equalsIgnoreCase(category.trim()));
    }

    public Transaction[] searchByType(TransactionType type) {
        return filter(t -> t.getTransactionType() == type);
    }

    /** Both dates are included in the range. */
    public Transaction[] searchByDateRange(LocalDate from, LocalDate to) {
        return filter(t -> !t.getDate().isBefore(from) && !t.getDate().isAfter(to));
    }

    public Transaction[] getAllTransactions() {
        return filter(t -> true);
    }

    /**
     * Builds a new array holding only the transactions that satisfy the condition.
     * The array is counted first, then filled, so it is exactly the right size.
     */
    private Transaction[] filter(Predicate<Transaction> condition) {
        int matches = 0;
        for (int i = 0; i < count; i++) {
            if (condition.test(transactions[i])) {
                matches++;
            }
        }
        Transaction[] result = new Transaction[matches];
        int position = 0;
        for (int i = 0; i < count; i++) {
            if (condition.test(transactions[i])) {
                result[position] = transactions[i];
                position++;
            }
        }
        return result;
    }

    // =====================================================================
    // Sorting and display
    // =====================================================================

    /** Insertion sort on a copy of the list: by ID, by date (oldest first) or by amount (largest first). */
    public static void sortTransactions(Transaction[] list, int mode) {
        for (int i = 1; i < list.length; i++) {
            Transaction key = list[i];
            int j = i - 1;
            while (j >= 0 && comesAfter(list[j], key, mode)) {
                list[j + 1] = list[j];
                j--;
            }
            list[j + 1] = key;
        }
    }

    private static boolean comesAfter(Transaction a, Transaction b, int mode) {
        if (mode == SORT_DATE) {
            return a.getDate().isAfter(b.getDate());
        }
        if (mode == SORT_AMOUNT) {
            return a.getAmount() < b.getAmount();
        }
        return a.getTransactionId() > b.getTransactionId();
    }

    /** Prints the given transactions as a table. */
    public void displayTransactions(Transaction[] list) {
        if (list.length == 0) {
            System.out.println("No transactions to display.");
            return;
        }
        System.out.println(Transaction.tableHeader());
        for (Transaction t : list) {
            System.out.println(t.toTableRow());
        }
        System.out.println("-".repeat(84));
        System.out.println(list.length + " transaction(s) shown.");
    }

    // =====================================================================
    // Calculations (always computed from the stored transactions)
    // =====================================================================

    /**
     * Adds up transactions of one type.
     * category == null means any category; month == 0 means any month.
     */
    private double total(TransactionType type, String category, int month, int year) {
        double sum = 0;
        for (int i = 0; i < count; i++) {
            Transaction t = transactions[i];
            if (t.getTransactionType() != type) {
                continue;
            }
            if (category != null && !t.getCategory().equals(category)) {
                continue;
            }
            if (month != 0 && (t.getDate().getMonthValue() != month || t.getDate().getYear() != year)) {
                continue;
            }
            sum += t.getAmount();
        }
        return sum;
    }

    private int countOfType(TransactionType type) {
        int number = 0;
        for (int i = 0; i < count; i++) {
            if (transactions[i].getTransactionType() == type) {
                number++;
            }
        }
        return number;
    }

    public double calculateTotalIncome() {
        return total(TransactionType.INCOME, null, 0, 0);
    }

    public double calculateTotalExpenses() {
        return total(TransactionType.EXPENSE, null, 0, 0);
    }

    public double calculateBalance() {
        return calculateTotalIncome() - calculateTotalExpenses();
    }

    public double calculateExpensesForMonth(int month, int year) {
        return total(TransactionType.EXPENSE, null, month, year);
    }

    /** Returns the largest expense, or null if there are no expenses. */
    public Transaction findHighestExpense() {
        Transaction highest = null;
        for (int i = 0; i < count; i++) {
            Transaction t = transactions[i];
            if (t.getTransactionType() == TransactionType.EXPENSE
                    && (highest == null || t.getAmount() > highest.getAmount())) {
                highest = t;
            }
        }
        return highest;
    }

    public double calculateAverageExpense() {
        int expenses = countOfType(TransactionType.EXPENSE);
        return expenses == 0 ? 0 : calculateTotalExpenses() / expenses;
    }

    // =====================================================================
    // Reports
    // =====================================================================

    public void generateFinancialReport() {
        System.out.println("\n===== FINANCIAL SUMMARY (all transactions) =====");
        if (count == 0) {
            System.out.println("No transactions recorded yet.");
            return;
        }
        System.out.printf("Total income    : %s%n", Utils.money(calculateTotalIncome()));
        System.out.printf("Total expenses  : %s%n", Utils.money(calculateTotalExpenses()));
        System.out.printf("Current balance : %s%n", Utils.money(calculateBalance()));
        System.out.printf("Average expense : %s%n", Utils.money(calculateAverageExpense()));

        Transaction highest = findHighestExpense();
        if (highest == null) {
            System.out.println("Highest expense : none recorded");
        } else {
            System.out.println("Highest expense :");
            highest.displayDetails();
        }
        System.out.println("\nExpenses by category:");
        printCategoryBreakdown(0, 0);
    }

    public void generateMonthlySummary(int month, int year) {
        System.out.println("\n===== MONTHLY SUMMARY: " + Utils.monthName(month) + " " + year + " =====");
        int inMonth = 0;
        for (int i = 0; i < count; i++) {
            if (transactions[i].getDate().getMonthValue() == month && transactions[i].getDate().getYear() == year) {
                inMonth++;
            }
        }
        if (inMonth == 0) {
            System.out.println("No transactions recorded for this month.");
            return;
        }
        double income = total(TransactionType.INCOME, null, month, year);
        double expenses = total(TransactionType.EXPENSE, null, month, year);
        System.out.printf("Transactions    : %d%n", inMonth);
        System.out.printf("Total income    : %s%n", Utils.money(income));
        System.out.printf("Total expenses  : %s%n", Utils.money(expenses));
        System.out.printf("Balance         : %s%n", Utils.money(income - expenses));
        System.out.println("\nExpenses by category:");
        printCategoryBreakdown(month, year);
    }

    public void displayCategoryReport() {
        System.out.println("\n===== CATEGORY-WISE EXPENSE REPORT =====");
        printCategoryBreakdown(0, 0);
    }

    /** Prints each category's expense total and its share of all expenses (month 0 = all time). */
    private void printCategoryBreakdown(int month, int year) {
        double totalExpenses = total(TransactionType.EXPENSE, null, month, year);
        if (totalExpenses == 0) {
            System.out.println("  No expenses recorded.");
            return;
        }
        System.out.printf("  %-15s %12s %10s%n", "Category", "Total", "Share");
        for (String category : CATEGORIES) {
            double sum = total(TransactionType.EXPENSE, category, month, year);
            if (sum > 0) {
                System.out.printf("  %-15s %12s %10s%n", category, Utils.money(sum), Utils.percent(sum / totalExpenses * 100));
            }
        }
        System.out.printf("  %-15s %12s%n", "TOTAL", Utils.money(totalExpenses));
    }

    /** Bonus: text-based bar chart of expenses by category. */
    public void displayExpenseChart() {
        System.out.println("\n===== EXPENSES BY CATEGORY (chart) =====");
        double[] sums = new double[CATEGORIES.length];
        double largest = 0;
        for (int i = 0; i < CATEGORIES.length; i++) {
            sums[i] = total(TransactionType.EXPENSE, CATEGORIES[i], 0, 0);
            largest = Math.max(largest, sums[i]);
        }
        if (largest == 0) {
            System.out.println("No expenses recorded.");
            return;
        }
        final int maxBar = 40;
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (sums[i] > 0) {
                int length = Math.max(1, (int) Math.round(sums[i] / largest * maxBar));
                System.out.printf("%-15s %s (%s)%n", CATEGORIES[i], "#".repeat(length), Utils.money(sums[i]));
            }
        }
    }

    // =====================================================================
    // Budgets
    // =====================================================================

    public void setBudget(int month, int year, double amount) {
        Budget existing = getBudget(month, year);
        if (existing != null) {
            existing.setBudget(amount);
            return;
        }
        if (budgetCount >= MAX_BUDGETS) {
            throw new IllegalStateException("Budget storage is full (maximum " + MAX_BUDGETS + " months).");
        }
        budgets[budgetCount] = new Budget(month, year, amount);
        budgetCount++;
    }

    /** Returns the budget for that month, or null if none was set. */
    public Budget getBudget(int month, int year) {
        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getMonth() == month && budgets[i].getYear() == year) {
                return budgets[i];
            }
        }
        return null;
    }

    public void displayBudgetStatus(int month, int year) {
        System.out.println("\n===== BUDGET STATUS: " + Utils.monthName(month) + " " + year + " =====");
        Budget budget = getBudget(month, year);
        if (budget == null) {
            System.out.println("No budget has been set for this month. Use option 8 to set one.");
            return;
        }
        double spent = calculateExpensesForMonth(month, year);
        System.out.printf("Monthly budget   : %s%n", Utils.money(budget.getMonthlyBudget()));
        System.out.printf("Spent so far     : %s%n", Utils.money(spent));
        System.out.printf("Remaining        : %s%n", Utils.money(budget.calculateRemainingBudget(spent)));
        System.out.printf("Percentage spent : %s%n", Utils.percent(budget.calculateBudgetPercentage(spent)));
        System.out.println(budget.checkBudgetStatus(spent));
    }

    /** Returns a warning/alert message for that month, or null if there is no budget or spending is fine. */
    public String getBudgetWarning(int month, int year) {
        Budget budget = getBudget(month, year);
        if (budget == null) {
            return null;
        }
        double spent = calculateExpensesForMonth(month, year);
        return budget.needsAttention(spent) ? budget.checkBudgetStatus(spent) : null;
    }

    // =====================================================================
    // Recurring expenses (bonus)
    // =====================================================================

    public void addRecurringExpense(String description, String category, double amount, int dayOfMonth) {
        String validCategory = normalizeCategory(category);
        if (validCategory == null) {
            throw new IllegalArgumentException("Unknown category: " + category);
        }
        if (recurringCount >= MAX_RECURRING) {
            throw new IllegalStateException("Recurring list is full (maximum " + MAX_RECURRING + ").");
        }
        recurring[recurringCount] = new RecurringTransaction(description, validCategory, amount, dayOfMonth);
        recurringCount++;
    }

    public void displayRecurringExpenses() {
        if (recurringCount == 0) {
            System.out.println("No recurring expenses defined.");
            return;
        }
        System.out.printf("%-4s %-28s %-15s %12s %s%n", "No.", "Description", "Category", "Amount", "Day");
        System.out.println("-".repeat(70));
        for (int i = 0; i < recurringCount; i++) {
            RecurringTransaction r = recurring[i];
            System.out.printf("%-4d %-28s %-15s %12s %d%n", i + 1, Utils.truncate(r.getDescription(), 28),
                    r.getCategory(), Utils.money(r.getAmount()), r.getDayOfMonth());
        }
    }

    /**
     * Creates one expense per recurring item for the chosen month.
     * Items already generated for that month are skipped, so running it twice does not duplicate anything.
     */
    public int generateRecurringForMonth(int month, int year) {
        int created = 0;
        for (int i = 0; i < recurringCount; i++) {
            RecurringTransaction r = recurring[i];
            LocalDate date = r.dateFor(month, year);
            if (expenseExists(r, date)) {
                continue;
            }
            if (isFull()) {
                break;
            }
            addTransaction(TransactionType.EXPENSE, r.getAmount(), r.getCategory(), r.getDescription(), date);
            created++;
        }
        return created;
    }

    private boolean expenseExists(RecurringTransaction r, LocalDate date) {
        for (int i = 0; i < count; i++) {
            Transaction t = transactions[i];
            if (t.getTransactionType() == TransactionType.EXPENSE && t.getDate().equals(date)
                    && t.getCategory().equals(r.getCategory()) && t.getDescription().equals(r.getDescription())
                    && t.getAmount() == r.getAmount()) {
                return true;
            }
        }
        return false;
    }
}

import java.io.IOException;
import java.time.LocalDate;

/**
 * Entry point. Shows the menu, reads the user's choices and calls the other classes.
 */
public class ExpenseTrackerApplication {

    private static final ExpenseTracker tracker = new ExpenseTracker();

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("      PERSONAL EXPENSE TRACKER");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputHelper.readInt("Enter your choice (1-14): ", 1, 14);
            try {
                switch (choice) {
                    case 1: addTransaction(); break;
                    case 2: updateTransaction(); break;
                    case 3: deleteTransaction(); break;
                    case 4: displayAll(); break;
                    case 5: searchTransactions(); break;
                    case 6: financialSummary(); break;
                    case 7: tracker.displayCategoryReport(); break;
                    case 8: setBudget(); break;
                    case 9: viewBudgetStatus(); break;
                    case 10: running = false; break;
                    case 11: exportTransactions(); break;
                    case 12: importTransactions(); break;
                    case 13: tracker.displayExpenseChart(); break;
                    case 14: recurringMenu(); break;
                    default: break;
                }
            } catch (RuntimeException e) {
                // Safety net so an unexpected problem never closes the program.
                System.out.println("Something went wrong: " + e.getMessage());
            }
            if (running) {
                InputHelper.readLine("\nPress Enter to return to the main menu...");
            }
        }
        System.out.println("Thank you for using the Personal Expense Tracker. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n================ MAIN MENU ================");
        System.out.println(" 1. Add Income/Expense");
        System.out.println(" 2. Update Transaction");
        System.out.println(" 3. Delete Transaction");
        System.out.println(" 4. Display All Transactions");
        System.out.println(" 5. Search Transactions");
        System.out.println(" 6. Financial Summary");
        System.out.println(" 7. Category-wise Expense Report");
        System.out.println(" 8. Set Monthly Budget");
        System.out.println(" 9. View Monthly Budget Status");
        System.out.println("10. Exit");
        System.out.println("--------------- Bonus features ------------");
        System.out.println("11. Export Transactions to CSV");
        System.out.println("12. Import Transactions from CSV");
        System.out.println("13. Expense Chart (text-based)");
        System.out.println("14. Recurring Expenses");
        System.out.println("===========================================");
    }

    // ---------------------------------------------------------------
    // 1. Add
    // ---------------------------------------------------------------
    private static void addTransaction() {
        System.out.println("\n--- Add Income/Expense ---");
        if (tracker.isFull()) {
            System.out.println("Error: storage is full (maximum " + ExpenseTracker.MAX_TRANSACTIONS
                    + " transactions). Delete a transaction first.");
            return;
        }
        TransactionType type = InputHelper.chooseType();
        double amount = InputHelper.readPositiveDouble("Amount: ");
        String category = InputHelper.chooseCategory();
        String description = InputHelper.readNonEmpty("Description: ");
        LocalDate date = InputHelper.readDate("Date (yyyy-MM-dd, press Enter for today): ", true);

        try {
            Transaction saved = tracker.addTransaction(type, amount, category, description, date);
            System.out.println("\nSuccess! Transaction saved:");
            saved.displayDetails();
            if (type == TransactionType.EXPENSE) {
                String warning = tracker.getBudgetWarning(date.getMonthValue(), date.getYear());
                if (warning != null) {
                    System.out.println("\n" + warning);
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // 2. Update
    // ---------------------------------------------------------------
    private static void updateTransaction() {
        System.out.println("\n--- Update Transaction ---");
        int id = InputHelper.readInt("Enter the transaction ID: ", 1, Integer.MAX_VALUE);
        Transaction current = tracker.searchTransaction(id);
        if (current == null) {
            System.out.println("Error: transaction " + id + " does not exist.");
            return;
        }
        System.out.println("Current details:");
        current.displayDetails();
        System.out.println("\nPress Enter to keep a value, or type a new one.");

        Double newAmount = InputHelper.readOptionalAmount("New amount: ");
        double amount = newAmount == null ? current.getAmount() : newAmount;

        String category = InputHelper.readYesNo("Change the category? (y/n): ")
                ? InputHelper.chooseCategory() : current.getCategory();

        String newDescription = InputHelper.readLine("New description: ");
        String description = newDescription.isEmpty() ? current.getDescription() : newDescription;

        LocalDate newDate = InputHelper.readOptionalDate("New date (yyyy-MM-dd): ");
        LocalDate date = newDate == null ? current.getDate() : newDate;

        try {
            tracker.updateTransaction(id, amount, category, description, date);
            System.out.println("\nSuccess! Updated transaction:");
            tracker.searchTransaction(id).displayDetails();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + " Nothing was changed.");
        }
    }

    // ---------------------------------------------------------------
    // 3. Delete
    // ---------------------------------------------------------------
    private static void deleteTransaction() {
        System.out.println("\n--- Delete Transaction ---");
        int id = InputHelper.readInt("Enter the transaction ID: ", 1, Integer.MAX_VALUE);
        Transaction found = tracker.searchTransaction(id);
        if (found == null) {
            System.out.println("Error: transaction " + id + " does not exist.");
            return;
        }
        System.out.println("This transaction will be deleted:");
        found.displayDetails();
        if (InputHelper.readYesNo("Permanently delete it? (y/n): ")) {
            tracker.deleteTransaction(id);
            System.out.println("Transaction " + id + " was deleted.");
        } else {
            System.out.println("Delete cancelled. Nothing was changed.");
        }
    }

    // ---------------------------------------------------------------
    // 4. Display all
    // ---------------------------------------------------------------
    private static void displayAll() {
        System.out.println("\n--- All Transactions ---");
        if (tracker.getCount() == 0) {
            System.out.println("No transactions recorded yet. Use option 1 to add one.");
            return;
        }
        System.out.println("Sort by:  1. ID   2. Date (oldest first)   3. Amount (largest first)");
        int mode = InputHelper.readInt("Choose (1-3): ", 1, 3);
        Transaction[] all = tracker.getAllTransactions();
        ExpenseTracker.sortTransactions(all, mode);
        System.out.println();
        tracker.displayTransactions(all);
    }

    // ---------------------------------------------------------------
    // 5. Search
    // ---------------------------------------------------------------
    private static void searchTransactions() {
        System.out.println("\n--- Search Transactions ---");
        System.out.println("1. By transaction ID");
        System.out.println("2. By category");
        System.out.println("3. By type (Income/Expense)");
        System.out.println("4. By date range");
        System.out.println("5. Back to main menu");
        int choice = InputHelper.readInt("Choose (1-5): ", 1, 5);

        Transaction[] results;
        switch (choice) {
            case 1:
                int id = InputHelper.readInt("Enter the transaction ID: ", 1, Integer.MAX_VALUE);
                Transaction found = tracker.searchTransaction(id);
                results = found == null ? new Transaction[0] : new Transaction[]{found};
                break;
            case 2:
                results = tracker.searchByCategory(InputHelper.chooseCategory());
                break;
            case 3:
                results = tracker.searchByType(InputHelper.chooseType());
                break;
            case 4:
                LocalDate from = InputHelper.readDate("Start date (yyyy-MM-dd): ", false);
                LocalDate to = InputHelper.readDate("End date (yyyy-MM-dd): ", false);
                while (to.isBefore(from)) {
                    System.out.println("Error: the end date cannot be before the start date.");
                    to = InputHelper.readDate("End date (yyyy-MM-dd): ", false);
                }
                results = tracker.searchByDateRange(from, to);
                break;
            default:
                return;
        }
        System.out.println();
        if (results.length == 0) {
            System.out.println("No matching transactions found.");
        } else {
            tracker.displayTransactions(results);
        }
    }

    // ---------------------------------------------------------------
    // 6. Financial summary
    // ---------------------------------------------------------------
    private static void financialSummary() {
        System.out.println("\n--- Financial Summary ---");
        System.out.println("1. Overall summary");
        System.out.println("2. Monthly summary");
        int choice = InputHelper.readInt("Choose (1-2): ", 1, 2);
        if (choice == 1) {
            tracker.generateFinancialReport();
        } else {
            int month = InputHelper.readInt("Month (1-12): ", 1, 12);
            int year = InputHelper.readInt("Year (e.g. 2026): ", 1900, 2100);
            tracker.generateMonthlySummary(month, year);
        }
    }

    // ---------------------------------------------------------------
    // 8 and 9. Budget
    // ---------------------------------------------------------------
    private static void setBudget() {
        System.out.println("\n--- Set Monthly Budget ---");
        int month = InputHelper.readInt("Month (1-12): ", 1, 12);
        int year = InputHelper.readInt("Year (e.g. 2026): ", 1900, 2100);
        double amount = InputHelper.readPositiveDouble("Budget amount: ");
        try {
            tracker.setBudget(month, year, amount);
            System.out.println("Budget for " + Utils.monthName(month) + " " + year + " set to " + Utils.money(amount) + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewBudgetStatus() {
        System.out.println("\n--- Monthly Budget Status ---");
        int month = InputHelper.readInt("Month (1-12): ", 1, 12);
        int year = InputHelper.readInt("Year (e.g. 2026): ", 1900, 2100);
        tracker.displayBudgetStatus(month, year);
    }

    // ---------------------------------------------------------------
    // 11 and 12. CSV export / import
    // ---------------------------------------------------------------
    private static void exportTransactions() {
        System.out.println("\n--- Export to CSV ---");
        if (tracker.getCount() == 0) {
            System.out.println("There are no transactions to export.");
            return;
        }
        String path = InputHelper.readLine("File name (Enter for transactions_export.csv): ");
        if (path.isEmpty()) {
            path = "transactions_export.csv";
        }
        try {
            int written = FileManager.exportToCsv(tracker.getAllTransactions(), path);
            System.out.println("Exported " + written + " transaction(s) to " + path);
        } catch (IOException e) {
            System.out.println("Error: could not write the file (" + e.getMessage() + ").");
        }
    }

    private static void importTransactions() {
        System.out.println("\n--- Import from CSV ---");
        String path = InputHelper.readLine("File name (Enter for data/sample_transactions.csv): ");
        if (path.isEmpty()) {
            path = "data/sample_transactions.csv";
        }
        try {
            int[] result = FileManager.importFromCsv(tracker, path);
            System.out.println("Imported " + result[0] + " transaction(s), skipped " + result[1] + ".");
        } catch (IOException e) {
            System.out.println("Error: could not read the file (" + e.getMessage() + ").");
        }
    }

    // ---------------------------------------------------------------
    // 14. Recurring expenses
    // ---------------------------------------------------------------
    private static void recurringMenu() {
        System.out.println("\n--- Recurring Expenses ---");
        System.out.println("1. Add a recurring expense");
        System.out.println("2. View recurring expenses");
        System.out.println("3. Generate transactions for a month");
        int choice = InputHelper.readInt("Choose (1-3): ", 1, 3);
        if (choice == 1) {
            String description = InputHelper.readNonEmpty("Description (e.g. Rent, Netflix): ");
            String category = InputHelper.chooseCategory();
            double amount = InputHelper.readPositiveDouble("Amount: ");
            int day = InputHelper.readInt("Day of the month it is charged (1-31): ", 1, 31);
            try {
                tracker.addRecurringExpense(description, category, amount, day);
                System.out.println("Recurring expense saved.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else if (choice == 2) {
            tracker.displayRecurringExpenses();
        } else {
            if (tracker.getRecurringCount() == 0) {
                System.out.println("No recurring expenses defined yet.");
                return;
            }
            int month = InputHelper.readInt("Month (1-12): ", 1, 12);
            int year = InputHelper.readInt("Year (e.g. 2026): ", 1900, 2100);
            int created = tracker.generateRecurringForMonth(month, year);
            System.out.println(created + " transaction(s) created for " + Utils.monthName(month) + " " + year + ".");
            if (tracker.isFull()) {
                System.out.println("Note: storage is full, so some items may not have been created.");
            }
        }
    }
}

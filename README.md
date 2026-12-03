# Personal Expense Tracker (Java, console application)

A menu-driven program for recording income and expenses, searching and sorting them, producing
summaries, and watching a monthly budget. Transactions are stored in an **array of `Transaction`
objects** (maximum 100). No `ArrayList` or other collection is used to store them.

## How to compile and run

You need JDK 11 or newer (`javac -version` should work).

From the project folder (the one that contains `src` and `data`):

```
mkdir out
javac -d out src/*.java
java -cp out ExpenseTrackerApplication


Run it from the project folder so the sample data path `data/sample_transactions.csv` is found.

In VS Code you can also open the folder and press Run on `ExpenseTrackerApplication.java`
(open the folder that contains `data`, so the relative path works).

## Loading the sample dataset

The sample dataset is `data/sample_transactions.csv` (18 transactions for October and November 2026).
Start the program, choose **12. Import Transactions from CSV**, and press Enter to accept the default file.

## Menu

| Option | What it does |
|---|---|
| 1 | Add income or expense (ID generated automatically) |
| 2 | Update a transaction by ID (amount, category, description, date) |
| 3 | Delete a transaction by ID (shows details, asks for confirmation) |
| 4 | Display all transactions in a table, sorted by ID, date or amount |
| 5 | Search by ID, category, type or date range |
| 6 | Financial summary: overall report or monthly report |
| 7 | Category-wise expense report |
| 8 | Set a monthly budget |
| 9 | View budget status (remaining, percentage spent, 80% warning, exceeded alert) |
| 10 | Exit |
| 11 | Bonus: export to CSV |
| 12 | Bonus: import from CSV (invalid rows are skipped with a message) |
| 13 | Bonus: text-based bar chart of expenses by category |
| 14 | Bonus: recurring expenses (add, view, generate for a month) |

Valid categories: Food, Transportation, Rent, Entertainment, Shopping, Salary, Other.
Dates use the format `yyyy-MM-dd` (example: `2026-11-28`).

## Classes and methods

| Class | Responsibility |
|---|---|
| `Transaction` | One income/expense record: `transactionId`, `transactionType`, `amount`, `category`, `description`, `date`. Constructor, getters, validating setters, `displayDetails()`, `toTableRow()`. |
| `TransactionType` | Enum with `INCOME` and `EXPENSE`. |
| `ExpenseTracker` | Holds the transaction array and the count. `addTransaction()`, `updateTransaction()`, `deleteTransaction()` (shifts the array left), `searchTransaction()`, `searchByCategory()`, `searchByType()`, `searchByDateRange()`, `sortTransactions()` (insertion sort), `displayTransactions()`, `calculateTotalIncome()`, `calculateTotalExpenses()`, `calculateBalance()`, `findHighestExpense()`, `calculateAverageExpense()`, `generateFinancialReport()`, `generateMonthlySummary()`, `displayCategoryReport()`, plus budget, chart and recurring-expense methods. |
| `Budget` | One month's budget: `monthlyBudget`, `month`, `year`. `setBudget()`, `calculateRemainingBudget()`, `calculateBudgetPercentage()`, `checkBudgetStatus()`. |
| `RecurringTransaction` | A recurring expense charged on a fixed day each month. |
| `FileManager` | CSV export and import, including quoted text and row validation. |
| `InputHelper` | All keyboard input. Re-asks until the answer is valid, so bad input cannot crash the program. |
| `Utils` | Money formatting, strict date parsing, month names. |
| `ExpenseTrackerApplication` | `main()`, the menu loop, and one method per menu option. |

## Design notes

- **Arrays only:** `Transaction[100]` plus an `int count`. Deleting shifts later elements left; the
  last slot is set to `null`. Adding to a full array shows an error message.
- **Dynamic calculations:** totals, averages, category reports and budget percentages are always computed
  from the stored transactions. Nothing is cached.
- **Validation:** amounts must be greater than zero; descriptions and categories cannot be empty;
  dates must be real dates (`2026-02-30` is rejected); menu and number input is checked; an update that fails
  validation leaves the original record unchanged.
- **IDs** are never reused, even after a delete.
- **Budget:** a warning appears at 80% of the budget and an alert when it is exceeded. It is also shown
  right after you add an expense in a month that has a budget.

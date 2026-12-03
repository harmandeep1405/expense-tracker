import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * All keyboard input goes through this class. Every method keeps asking until the user
 * gives a valid answer, so bad input can never crash the program.
 */
public class InputHelper {

    private static final Scanner scanner = new Scanner(System.in);

    private InputHelper() { }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nNo more input. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public static String readNonEmpty(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Error: this field cannot be empty.");
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Error: enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Error: '" + text + "' is not a valid whole number.");
            }
        }
    }

    public static double readPositiveDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            Double value = parseAmount(text);
            if (value != null) {
                return value;
            }
        }
    }

    /** Like readPositiveDouble, but pressing Enter returns null (meaning "keep the current value"). */
    public static Double readOptionalAmount(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) {
                return null;
            }
            Double value = parseAmount(text);
            if (value != null) {
                return value;
            }
        }
    }

    private static Double parseAmount(String text) {
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                System.out.println("Error: '" + text + "' is not a valid amount.");
            } else if (value <= 0) {
                System.out.println("Error: the amount must be greater than zero.");
            } else {
                return value;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: '" + text + "' is not a valid number (example: 25.50).");
        }
        return null;
    }

    /** Reads a yyyy-MM-dd date. If allowToday is true, pressing Enter means today. */
    public static LocalDate readDate(String prompt, boolean allowToday) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && allowToday) {
                return LocalDate.now();
            }
            try {
                return Utils.parseDate(text);
            } catch (DateTimeParseException e) {
                System.out.println("Error: '" + text + "' is not a valid date. Use yyyy-MM-dd (example: 2026-11-28).");
            }
        }
    }

    /** Pressing Enter returns null (keep the current date). */
    public static LocalDate readOptionalDate(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) {
                return null;
            }
            try {
                return Utils.parseDate(text);
            } catch (DateTimeParseException e) {
                System.out.println("Error: '" + text + "' is not a valid date. Use yyyy-MM-dd (example: 2026-11-28).");
            }
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt).toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("Error: please answer y or n.");
        }
    }

    public static TransactionType chooseType() {
        System.out.println("Transaction type:");
        System.out.println("  1. Income");
        System.out.println("  2. Expense");
        return readInt("Choose (1-2): ", 1, 2) == 1 ? TransactionType.INCOME : TransactionType.EXPENSE;
    }

    public static String chooseCategory() {
        System.out.println("Category:");
        for (int i = 0; i < ExpenseTracker.CATEGORIES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + ExpenseTracker.CATEGORIES[i]);
        }
        int choice = readInt("Choose (1-" + ExpenseTracker.CATEGORIES.length + "): ", 1, ExpenseTracker.CATEGORIES.length);
        return ExpenseTracker.CATEGORIES[choice - 1];
    }
}

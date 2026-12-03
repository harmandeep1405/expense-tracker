import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

/**
 * Reads and writes transactions as CSV files.
 * Columns: id,type,amount,category,description,date
 */
public class FileManager {

    private FileManager() { }

    /** Writes the transactions to a CSV file and returns how many were written. */
    public static int exportToCsv(Transaction[] list, String path) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.println("id,type,amount,category,description,date");
            for (Transaction t : list) {
                out.println(t.getTransactionId() + ","
                        + t.getTransactionType().getLabel() + ","
                        + String.format(Locale.US, "%.2f", t.getAmount()) + ","
                        + t.getCategory() + ","
                        + quote(t.getDescription()) + ","
                        + Utils.formatDate(t.getDate()));
            }
        }
        return list.length;
    }

    /**
     * Reads a CSV file and adds each valid row to the tracker. Invalid rows are skipped with a message.
     * The id column is ignored because new IDs are generated automatically.
     * Returns {imported, skipped}.
     */
    public static int[] importFromCsv(ExpenseTracker tracker, String path) throws IOException {
        int imported = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || (lineNumber == 1 && line.toLowerCase().startsWith("id,"))) {
                    continue;   // blank line or the header row
                }
                if (tracker.isFull()) {
                    // Stop here instead of printing one error per remaining row.
                    System.out.println("  Storage is full (maximum " + ExpenseTracker.MAX_TRANSACTIONS
                            + " transactions). The remaining rows were not imported.");
                    skipped++;
                    while ((line = reader.readLine()) != null) {
                        if (!line.trim().isEmpty()) {
                            skipped++;
                        }
                    }
                    break;
                }
                try {
                    String[] fields = splitCsv(line);
                    if (fields.length != 6) {
                        throw new IllegalArgumentException("expected 6 columns but found " + fields.length);
                    }
                    TransactionType type = TransactionType.fromString(fields[1]);
                    double amount = Double.parseDouble(fields[2].trim());
                    tracker.addTransaction(type, amount, fields[3], fields[4], Utils.parseDate(fields[5]));
                    imported++;
                } catch (RuntimeException e) {
                    skipped++;
                    System.out.println("  Skipped line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return new int[]{imported, skipped};
    }

    /** Wraps text in quotes (and doubles any inner quotes) so commas inside it are safe. */
    private static String quote(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    /** Splits one CSV line into fields, respecting quoted text. Returns an empty array if there are too many fields. */
    private static String[] splitCsv(String line) {
        String[] fields = new String[20];
        int n = 0;
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                if (n >= fields.length) {
                    return new String[0];
                }
                fields[n++] = current.toString();
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (n >= fields.length) {
            return new String[0];
        }
        fields[n++] = current.toString();
        String[] result = new String[n];
        System.arraycopy(fields, 0, result, 0, n);
        return result;
    }
}

import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Small helper methods for formatting money and dates in one consistent way.
 */
public class Utils {

    // STRICT means impossible dates such as 2026-02-30 are rejected.
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private Utils() { }

    public static String money(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    public static String percent(double value) {
        return String.format(Locale.US, "%.1f%%", value);
    }

    /** Parses yyyy-MM-dd text. Throws DateTimeParseException if the text is not a real date. */
    public static LocalDate parseDate(String text) throws DateTimeParseException {
        return LocalDate.parse(text.trim(), DATE_FORMAT);
    }

    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    public static String monthName(int month) {
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    /** Shortens long text so table columns stay aligned. */
    public static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}

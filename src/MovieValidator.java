import javax.print.DocFlavor;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class MovieValidator {
    private static final int MIN_YEAR = 1888;
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int YEAR_OFFSET = 1;

    public static List<String> validate(String title, Integer year) {
        List<String> errors = new ArrayList<>();

        int maxYear = Year.now().getValue() + YEAR_OFFSET;

        if (title == null || title.isBlank()) {
            errors.add("Название не должно быть пустым");
        } else if (title.length() > MAX_TITLE_LENGTH) {
            errors.add("Название не должно превышать " + MAX_TITLE_LENGTH + " символов");
        }

        if (year == null) {
            errors.add("Год должен быть числом от " + MIN_YEAR + " до " + maxYear);
        } else if (year < MIN_YEAR || year > maxYear) {
            errors.add("Год должен быть между " + MIN_YEAR + " и " + maxYear);
        }

        return errors;
    }
}

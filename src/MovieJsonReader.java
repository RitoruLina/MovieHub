import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MovieJsonReader {

    private static final Pattern TITLE_FIELD = Pattern.compile("\"title\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern YEAR_FIELD = Pattern.compile("\"year\"\\s*:\\s*(-?\\d+)");

    private static final int CAPTURING_GROUP_INDEX = 1;

    public static class MalformedJsonException extends RuntimeException {
        public MalformedJsonException(String message) {
            super(message);
        }
    }

    public record ParsedMovieInput(String title, Integer year) {
    }

    public static ParsedMovieInput parse(String requestBody) {
        String trimmed = requestBody == null ? "" : requestBody.trim();

        boolean looksLikeJsonObject = !trimmed.isEmpty()
                && trimmed.startsWith("{")
                && trimmed.endsWith("}");

        if (!looksLikeJsonObject) {
            throw new MalformedJsonException("Некорректный JSON");
        }

        String title = extractTitle(trimmed);
        Integer year = extractYear(trimmed);

        return new ParsedMovieInput(title, year);
    }

    private static String extractTitle(String json) {
        Matcher matcher = TITLE_FIELD.matcher(json);
        return matcher.find() ? matcher.group(CAPTURING_GROUP_INDEX) : null;
    }

    private static Integer extractYear(String json) {
        Matcher matcher = YEAR_FIELD.matcher(json);
        return matcher.find() ? Integer.parseInt(matcher.group(CAPTURING_GROUP_INDEX)) : null;
    }
}

import java.util.List;
import java.util.stream.Collectors;

public class MovieJsonWriter {
    public static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static String toJson(Movie movie) {
        return "{\"id\":" + movie.id()
                + ",\"title\":\"" + escape(movie.title()) + "\""
                + ",\"year\":" + movie.year() + "}";
    }

    public static String toJsonArray(List<Movie> movies) {
        return movies.stream()
                .map(MovieJsonWriter::toJson)
                .collect(Collectors.joining(",", "[", "]"));
    }

    public static String toErrorJson(String error) {
        return "{\"error\":\"" + escape(error) + "\"}";
    }

    public static String toErrorJson(String error, List<String> details) {
        String detailsJson = details.stream()
                .map(detail -> "\"" + escape(detail) + "\"")
                .collect(Collectors.joining(",", "[", "]"));
        return "{\"error\":\"" + escape(error) + "\",\"details\":" + detailsJson + "}";
    }
}

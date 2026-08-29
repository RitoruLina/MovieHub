import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class MovieCollectionHandler implements HttpHandler {

    private static final int STATUS_OK = 200;
    private static final int STATUS_CREATED = 201;
    private static final int STATUS_BAD_REQUEST = 400;
    private static final int STATUS_METHOD_NOT_ALLOWED = 405;
    private static final int STATUS_UNSUPPORTIVE_MEDIA_TYPE = 415;
    private static final int STATUS_UNPROCESSABLE_ENTITY = 422;

    private static final String METHOD_GET = "GET";
    private static final String METHOD_POST = "POST";

    private static final String YEAR_PARAM = "year";

    private final MovieStorage storage;

    public MovieCollectionHandler(MovieStorage storage) {
        this.storage = storage;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        if (METHOD_GET.equalsIgnoreCase(method)) {
            handleGet(exchange);
        } else if (METHOD_POST.equalsIgnoreCase(method)) {
            handlePost(exchange);
        } else {
            HttpJsonResponder.sendEmpty(exchange, STATUS_METHOD_NOT_ALLOWED);
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = QueryParams.parse(exchange.getRequestURI().getRawQuery());

        if (queryParams.containsKey(YEAR_PARAM)) {
            handleGetFilteredByYear(exchange, queryParams.get(YEAR_PARAM));
            return;
        }

        String json = MovieJsonWriter.toJsonArray(storage.getAll());
        HttpJsonResponder.send(exchange, STATUS_OK, json);
    }

    private void handleGetFilteredByYear(HttpExchange exchange, String yearParam) throws IOException {
        try {
         int year = Integer.parseInt(yearParam);
         String json = MovieJsonWriter.toJsonArray(storage.getByYear(year));
         HttpJsonResponder.send(exchange, STATUS_OK, json);
        } catch (NumberFormatException notANumber) {
            String errorJson = MovieJsonWriter.toErrorJson("Некорректный параметр запроса - 'year'");
            HttpJsonResponder.send(exchange, STATUS_BAD_REQUEST, errorJson);
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        if (!hasJsonContentType(exchange)) {
            String errorJson = MovieJsonWriter.toErrorJson("Неподдерживаемый Content-Type");
            HttpJsonResponder.send(exchange, STATUS_UNSUPPORTIVE_MEDIA_TYPE, errorJson);
            return;
        }

        String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        MovieJsonReader.ParsedMovieInput input;
        try {
            input = MovieJsonReader.parse(requestBody);
        } catch (MovieJsonReader.MalformedJsonException malformedJson) {
            String errorJson = MovieJsonWriter.toErrorJson("Ошибка валидации", List.of("Некорректный JSON"));
            HttpJsonResponder.send(exchange, STATUS_UNPROCESSABLE_ENTITY, errorJson);
            return;
        }

        List<String> validationErrors = MovieValidator.validate(input.title(), input.year());
        if (!validationErrors.isEmpty()) {
            String errorJson = MovieJsonWriter.toErrorJson("Ошибка валидации", validationErrors);
            HttpJsonResponder.send(exchange, STATUS_UNPROCESSABLE_ENTITY, errorJson);
            return;
        }

        Movie createdMovie = storage.add(input.title(), input.year());
        HttpJsonResponder.send(exchange, STATUS_CREATED, MovieJsonWriter.toJson(createdMovie));
    }

    private boolean hasJsonContentType(HttpExchange exchange) {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        return contentType != null && contentType.toLowerCase().startsWith("application/json");
    }
}

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Optional;

public class MovieByIdHandler implements HttpHandler {

    private static final int STATUS_OK = 200;
    private static final int STATUS_NO_CONTENT = 204;
    private static final int STATUS_BAD_REQUEST = 400;
    private static final int STATUS_NOT_FOUND = 404;
    private static final int STATUS_METHOD_NOT_ALLOWED = 405;

    private static final String PATH_PREFIX = "/movies/";

    private static final String METHOD_GET = "GET";
    private static final String METHOD_DELETE = "DELETE";

    private final MovieStorage storage;

    public MovieByIdHandler(MovieStorage storage){
        this.storage = storage;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String idPart = exchange.getRequestURI().getPath().substring(PATH_PREFIX.length());

        Integer id = parseId(idPart);
        if (id == null) {
            String errorJson = MovieJsonWriter.toErrorJson("Некорректный ID");
            HttpJsonResponder.send(exchange, STATUS_BAD_REQUEST, errorJson);
            return;
        }

        if (METHOD_GET.equalsIgnoreCase(method)) {
            handleGet(exchange, id);
        } else if (METHOD_DELETE.equalsIgnoreCase(method)) {
            handleDelete(exchange, id);
        } else {
            HttpJsonResponder.sendEmpty(exchange, STATUS_METHOD_NOT_ALLOWED);
        }
    }

    private void handleGet(HttpExchange exchange, int id) throws IOException {
        Optional<Movie> movie = storage.getById(id);
        if (movie.isPresent()) {
            HttpJsonResponder.send(exchange, STATUS_OK, MovieJsonWriter.toJson(movie.get()));
        } else {
            HttpJsonResponder.send(exchange, STATUS_NOT_FOUND, MovieJsonWriter.toErrorJson("Фильм не найден"));
        }
    }

    private void handleDelete(HttpExchange exchange, int id) throws IOException {
        boolean deleted = storage.deleteById(id);
        if (deleted) {
            HttpJsonResponder.sendEmpty(exchange, STATUS_NO_CONTENT);
        } else {
            HttpJsonResponder.send(exchange, STATUS_NOT_FOUND, MovieJsonWriter.toErrorJson("Фильм не найден"));
        }
    }

    private Integer parseId(String idPart) {
        try {
            return Integer.parseInt(idPart);
        } catch (NumberFormatException notANumber) {
            return null;
        }
    }
}

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class HttpJsonResponder {
    public static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";

    private static final int UNDEFINE_LENGTH = -1;


    public static void send(HttpExchange exchange, int statusCode, String jsonBody) throws IOException {
        byte[] responseBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", CONTENT_TYPE_JSON);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream responseStream = exchange.getResponseBody()) {
            responseStream.write(responseBytes);
        }
    }

    public static void sendEmpty(HttpExchange exchange, int statusCode) throws IOException {
        exchange.sendResponseHeaders(statusCode, UNDEFINE_LENGTH);
        exchange.close();
    }
}

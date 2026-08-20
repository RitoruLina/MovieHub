import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GeneralApiTest extends ApiTestSupport {

    private static final int STATUS_METHOD_NOT_ALLOWED = 405;

    @Test
    void unsupportedMethodOnCollection() throws Exception {
        HttpResponse<String> response = put(BASE_URL);

        assertEquals(STATUS_METHOD_NOT_ALLOWED, response.statusCode());
    }

    @Test
    void unsupportedMethodOnMovieById() throws Exception {
        Movie movie = storage().add("Фильм", 2000);

        HttpResponse<String> response = put(BASE_URL + "/" + movie.id());

        assertEquals(STATUS_METHOD_NOT_ALLOWED, response.statusCode());
    }
}

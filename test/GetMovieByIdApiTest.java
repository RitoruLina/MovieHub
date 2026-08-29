import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GetMovieByIdApiTest extends ApiTestSupport {

    private static final int STATUS_OK = 200;
    private static final int STATUS_NOT_FOUND = 404;
    private static final int STATUS_BAD_REQUEST = 400;

    @Test
    void whenMovieExists() throws Exception {
        Movie movie = storage().add("Начало", 2010);

        HttpResponse<String> response = get(BASE_URL + "/" + movie.id());

        assertEquals(STATUS_OK, response.statusCode());
        assertJsonContentType(response);
        assertTrue(response.body().contains("Начало"));
    }

    @Test
    void whenMovieDoesNotExist() throws Exception {
        HttpResponse<String> response = get(BASE_URL + "/9999");

        assertEquals(STATUS_NOT_FOUND, response.statusCode());
    }

    @Test
    void withNonNumericId() throws Exception {
        HttpResponse<String> response = get(BASE_URL + "/abc");

        assertEquals(STATUS_BAD_REQUEST, response.statusCode());
    }
}

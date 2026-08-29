import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeleteMovieApiTest extends ApiTestSupport {

    private static final int STATUS_NO_CONTENT = 204;
    private static final int STATUS_NOT_FOUND = 404;
    private static final int STATUS_BAD_REQUEST = 400;

    @Test
    // удаляет фильм и выводит 204
    void whenMovieExists() throws Exception {
        Movie movie = storage().add("Интерстелар", 2014);

        HttpResponse<String> response = delete(BASE_URL + "/" + movie.id());

        assertEquals(STATUS_NO_CONTENT, response.statusCode());
        assertTrue(storage().getById(movie.id()).isEmpty());
    }

    @Test
    void whenMovieDoesNotExist() throws Exception {
        HttpResponse<String> response = delete(BASE_URL + "/9999");

        assertEquals(STATUS_NOT_FOUND, response.statusCode());
    }

    @Test
    void withNonNumericId() throws Exception {
        HttpResponse<String> response = delete(BASE_URL + "/abc");

        assertEquals(STATUS_BAD_REQUEST, response.statusCode());
    }
}

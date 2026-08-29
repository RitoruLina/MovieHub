import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

public class GetMoviesApiTest extends ApiTestSupport {

    private static final int STATUS_OK = 200;
    private static final int STATUS_BAD_REQUEST = 400;

    @Test
    void whenStorageIsEmpty() throws Exception {
        HttpResponse<String> response = get(BASE_URL);

        assertEquals(STATUS_OK, response.statusCode());
        assertJsonContentType(response);
        assertEquals("[]", response.body().trim());
    }

    @Test
    void whenMovieExist() throws Exception {
        storage().add("Титаник", 1997);
        storage().add("Начало", 2010);

        HttpResponse<String> response = get(BASE_URL);

        assertEquals(STATUS_OK, response.statusCode());
        assertTrue(response.body().contains("Титаник"));
        assertTrue(response.body().contains("Начало"));
    }

    @Test
    void withYearFilter() throws Exception {
        storage().add("Фильм 2005", 2005);
        storage().add("Другой фильм", 2010);

        HttpResponse<String> response = get(BASE_URL + "?year=2005");

        assertEquals(STATUS_OK, response.statusCode());
        assertTrue(response.body().contains("Фильм 2005"));
        assertFalse(response.body().contains("Другой фильм"));
    }

    @Test
    void withYearFilterAndNothingMatching() throws Exception {
        HttpResponse<String> response = get(BASE_URL + "?year=1900");

        assertEquals(STATUS_OK, response.statusCode());
        assertEquals("[]", response.body().trim());
    }

    @Test
    void withNonNumbericYear() throws Exception {
        HttpResponse<String> response = get(BASE_URL + "?year=abc");

        assertEquals(STATUS_BAD_REQUEST, response.statusCode());
    }
}

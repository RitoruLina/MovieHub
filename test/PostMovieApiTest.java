import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PostMovieApiTest extends ApiTestSupport {

    private static final int STATUS_CREATED = 201;
    private static final int STATUS_UNSUPPORTED_MEDIA_TYPE = 415;
    private static final int STATUS_UNPROCESSABLE_ENTITY = 422;

    private static final int FUTURE_YEAR_OFFSET = 5;

    private static final int MAX_TITLE_LENGTH = 100;
    private static final int TITLE_TOO_LONG_LENGTH = MAX_TITLE_LENGTH + 1;

    @Test
    void withValidData() throws Exception {
        String body = "{\"title\":\"Матрица\",\"year\":1999}";

        HttpResponse<String> response = post(BASE_URL, body, "application/json");

        if (response.statusCode() != STATUS_CREATED) {
            System.out.println("Ответ сервера " + response.body());
        }

        assertEquals(STATUS_CREATED, response.statusCode());
        assertJsonContentType(response);
        assertTrue(response.body().contains("\"title\":\"Матрица\""));
        assertTrue(response.body().contains("\"year\":1999"));
        assertTrue(response.body().contains("\"id\""));
    }

    @Test
    void withEmptyTitle() throws Exception {
        String body = "{\"title\":\"\",\"year\":2000}";

        HttpResponse<String> response = post(BASE_URL, body, "application/json");

        assertEquals(STATUS_UNPROCESSABLE_ENTITY, response.statusCode());
        assertTrue(response.body().contains("Название не должно быть пустым"));
    }

    @Test
    void withTitleLongerThan100Chars() throws Exception {
        String longTitle = "a".repeat(TITLE_TOO_LONG_LENGTH);

        String body = "{\"title\":\"" + longTitle + "\",\"year\":2000}";

        HttpResponse<String> response = post(BASE_URL, body, "application/json");

        assertEquals(STATUS_UNPROCESSABLE_ENTITY, response.statusCode());
        assertTrue(response.body().contains("100 символов"));
    }

    @Test
    void withYearbefore1888() throws Exception {
        String body = "{\"title\":\"Старый фильм\",\"year\":1800}";

        HttpResponse<String> response = post(BASE_URL, body, "application/json");

        assertEquals(STATUS_UNPROCESSABLE_ENTITY, response.statusCode());
        assertTrue(response.body().contains("Год должен быть между"));
    }

    @Test
    void withYearTooFarInFuture() throws Exception {
        int tooFarInFuture = Year.now().getValue() + FUTURE_YEAR_OFFSET;
        String body = "{\"title\":\"Фильм будущего\",\"year\":" + tooFarInFuture + "}";

        HttpResponse<String> response = post(BASE_URL, body, "application/json");

        assertEquals(STATUS_UNPROCESSABLE_ENTITY, response.statusCode());
        assertTrue(response.body().contains("Год должен быть между"));
    }

    @Test
    void withWrongContentType() throws Exception {
        String body = "{\"title\":\"\",\"year\":2000}";

        HttpResponse<String> response = post(BASE_URL, body, "text/plain");

        assertEquals(STATUS_UNSUPPORTED_MEDIA_TYPE, response.statusCode());
    }

    @Test
    void withMalformedJson() throws Exception {
        HttpResponse<String> response = post(BASE_URL, "это не json", "application/json");

        assertEquals(STATUS_UNPROCESSABLE_ENTITY, response.statusCode());
    }
}

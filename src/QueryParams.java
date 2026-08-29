import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class QueryParams {

    private static final int EXPECTED_PARTS = 2;
    private static final int KEY_INDEX = 0;
    private static final int VALUE_INDEX = 1;

    public static Map<String, String> parse(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return Map.of();
        }
        return Arrays.stream(rawQuery.split("&"))
                .map(pair -> pair.split("=", EXPECTED_PARTS))
                .filter(pair -> pair.length == EXPECTED_PARTS)
                . collect(Collectors.toMap(
                        pair -> pair[KEY_INDEX],
                        pair -> pair[VALUE_INDEX],
                        (firstValue, secondValue) -> secondValue
                ));
    }
}

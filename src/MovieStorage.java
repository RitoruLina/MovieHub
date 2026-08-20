import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class MovieStorage {

    private final Map<Integer, Movie> movies = new ConcurrentHashMap<>();

    private static final int INITIAL_ID = 0;
    // счетчик для выдачи следующего id, начинаем с 0, первый фильм получит id = 1
    private final AtomicInteger idGenerator = new AtomicInteger(INITIAL_ID);

    public List<Movie> getAll() {
        return movies.values().stream().collect(Collectors.toList());
    }

    public List<Movie> getByYear(int year) {
        return movies.values().stream()
                .filter(movie -> movie.year() == year)
                .collect(Collectors.toList());
    }

    public Optional<Movie> getById(int id) {
        return Optional.ofNullable(movies.get(id));
    }

    public Movie add(String title, int year) {
        int newId = idGenerator.incrementAndGet();
        Movie movie = new Movie(newId, title, year);
        movies.put(newId, movie);
        return movie;
    }

    public boolean deleteById(int id) {
        return movies.remove(id) != null;
    }

    public void clear() {
        movies.clear();
        idGenerator.set(INITIAL_ID);
    }
}

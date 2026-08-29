import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class MovieServer {

    private static final int PORT = 8080;
    private static final int DEFAULT_BACKLOG = 0;
    private static final int IMMEDIATE_SHUTDOWN_DELAY = 0;

    private final HttpServer server;
    private final MovieStorage storage;

    public MovieServer() {
        try {
            this.storage = new MovieStorage();
            this.server = HttpServer.create(new InetSocketAddress(PORT), DEFAULT_BACKLOG);

            this.server.createContext("/movies", new MovieCollectionHandler(storage));
            this.server.createContext("/movies/", new MovieByIdHandler(storage));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать HTTP-сервер", e);
        }
    }

    public void start() {
        server.start();
        System.out.println("Сервер запущен на порту " + PORT);
    }

    public void stop() {
        server.stop(IMMEDIATE_SHUTDOWN_DELAY);
        System.out.println("Сервер остановлен");
    }

    public MovieStorage getStorage() {
        return storage;
    }
}

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.io.*;
import java.nio.file.Files;

public class SimpleServer {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 🌐 Pages
        server.createContext("/", exchange -> serveFile(exchange, "index.html"));
        server.createContext("/dashboard", exchange -> serveFile(exchange, "dashboard.html"));
        server.createContext("/place", exchange -> serveFile(exchange, "place.html"));
        server.createContext("/track", exchange -> serveFile(exchange, "track.html"));

        // 🎨 Static
        server.createContext("/style.css", exchange -> serveFile(exchange, "style.css"));
        server.createContext("/script.js", exchange -> serveFile(exchange, "script.js"));

        // 🔥 API
        server.createContext("/order", new OrderHandler());

        server.start();

        System.out.println("Server started at http://localhost:8080");

        // Auto open browser
        Runtime.getRuntime().exec("open http://localhost:8080");
    }

    public static void serveFile(HttpExchange exchange, String fileName) throws IOException {

        File file = new File(fileName);

        if (!file.exists()) {
            String response = "404 Not Found";
            exchange.sendResponseHeaders(404, response.length());
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
            return;
        }

        byte[] response = Files.readAllBytes(file.toPath());

        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }
}
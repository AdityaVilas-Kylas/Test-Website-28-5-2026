import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserApiServer {
    private static final int PORT = 8080;
    private static final String GOREST_USERS_URL = "https://gorest.co.in/public/v2/users";
    private static final String ACCESS_TOKEN = "bd0d1a5778fa91a4ea8e74ceabbdc5637c2efd2d2d417ed91baec99006c9763d";

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final List<String> USERS = new ArrayList<>();
    private static final Pattern ID_PATTERN = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/users", UserApiServer::handleUsers);
        server.start();

        System.out.println("Java backend running at http://localhost:" + PORT);
    }

    private static void handleUsers(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 204, "");
            return;
        }

        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("GET".equals(method) && "/users".equals(path)) {
                proxyGetUsers(exchange);
                return;
            }

            if ("POST".equals(method) && "/users".equals(path)) {
                proxyCreateUser(exchange);
                return;
            }

            if ("PUT".equals(method) && path.startsWith("/users/")) {
                proxyUpdateUser(exchange, path);
                return;
            }

            sendJson(exchange, 404, "{\"message\":\"API not found\"}");
        } catch (Exception error) {
            sendJson(exchange, 500, "{\"message\":\"Backend error\"}");
            error.printStackTrace();
        }
    }

    private static void proxyGetUsers(HttpExchange exchange) throws IOException, InterruptedException {
        synchronized (USERS) {
            sendJson(exchange, 200, "[" + String.join(",", USERS) + "]");
        }
    }

    private static void proxyCreateUser(HttpExchange exchange) throws IOException, InterruptedException {
        String requestBody = readRequestBody(exchange);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GOREST_USERS_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + ACCESS_TOKEN)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            synchronized (USERS) {
                USERS.add(0, response.body());
            }
        }

        sendJson(exchange, response.statusCode(), response.body());
    }

    private static void proxyUpdateUser(HttpExchange exchange, String path) throws IOException, InterruptedException {
        String userId = path.substring("/users/".length());
        String requestBody = readRequestBody(exchange);

        if (findUserIndex(userId) == -1) {
            sendJson(exchange, 404, "{\"message\":\"User not found in this table\"}");
            return;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GOREST_USERS_URL + "/" + userId))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + ACCESS_TOKEN)
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            synchronized (USERS) {
                int userIndex = findUserIndex(userId);

                if (userIndex != -1) {
                    USERS.set(userIndex, response.body());
                }
            }
        }

        sendJson(exchange, response.statusCode(), response.body());
    }

    private static int findUserIndex(String userId) {
        synchronized (USERS) {
            for (int index = 0; index < USERS.size(); index++) {
                if (userId.equals(extractUserId(USERS.get(index)))) {
                    return index;
                }
            }
        }

        return -1;
    }

    private static String extractUserId(String userJson) {
        Matcher matcher = ID_PATTERN.matcher(userJson);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static String readRequestBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        sendResponse(exchange, statusCode, body);
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }
}

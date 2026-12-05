package net.alex9849.cocktailpi.testsupport;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

/**
 * Minimal HTTP client for endpoint tests: real requests against the running test server, authenticated via JWT.
 */
public class ApiClient {
    private static final ObjectMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private final String baseUrl;
    private final String token;
    /** X-Forwarded-For header (null: none) */
    private final String forwardedFor;

    public record Response(int status, JsonNode body, String location) {
        public long id() {
            if (body != null && body.has("id")) {
                return body.get("id").asLong();
            }
            if (location != null) {
                return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
            }
            throw new IllegalStateException("Response contains no id (status " + status + ", body " + body + ")");
        }
    }

    private ApiClient(String baseUrl, String token, String forwardedFor) {
        this.baseUrl = baseUrl;
        this.token = token;
        this.forwardedFor = forwardedFor;
    }

    public static ApiClient anonymous(int port) {
        return new ApiClient("http://localhost:" + port, null, null);
    }

    /** Client without token that claims to be the given client (like a reverse proxy would). */
    public static ApiClient forwardedFor(int port, String forwardedFor) {
        return new ApiClient("http://localhost:" + port, null, forwardedFor);
    }

    public static ApiClient login(int port, String username, String password) {
        Response response = anonymous(port).post("/api/auth/login",
                Map.of("username", username, "password", password, "remember", false));
        if (response.status() != 200) {
            throw new IllegalStateException("Login of " + username + " failed: " + response);
        }
        return new ApiClient("http://localhost:" + port, response.body().get("accessToken").asString(), null);
    }

    /** Client that sends the given JWT (e.g. an invalid one). */
    public static ApiClient withToken(int port, String token) {
        return new ApiClient("http://localhost:" + port, token, null);
    }

    public static String json(Object value) {
        return JSON.writeValueAsString(value);
    }

    public Response get(String path) {
        return send("GET", path, null, null);
    }

    public Response delete(String path) {
        return send("DELETE", path, null, null);
    }

    public Response delete(String path, Object body) {
        return sendJson("DELETE", path, body);
    }

    public Response post(String path, Object body) {
        return sendJson("POST", path, body);
    }

    public Response put(String path, Object body) {
        return sendJson("PUT", path, body);
    }

    public Response patch(String path, Object body) {
        return sendJson("PATCH", path, body);
    }

    private Response sendJson(String method, String path, Object body) {
        String content = body == null ? "" : (body instanceof String s ? s : json(body));
        return send(method, path, HttpRequest.BodyPublishers.ofString(content), "application/json");
    }

    /** Multipart request with one JSON part (like the frontend sends recipes, ingredients and event actions). */
    public Response multipart(String method, String path, String partName, Object jsonPart) {
        String boundary = UUID.randomUUID().toString();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + partName + "\"; filename=\"blob\"\r\n"
                    + "Content-Type: application/json\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(json(jsonPart).getBytes(StandardCharsets.UTF_8));
            out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return send(method, path, HttpRequest.BodyPublishers.ofByteArray(out.toByteArray()),
                "multipart/form-data; boundary=" + boundary);
    }

    private Response send(String method, String path, HttpRequest.BodyPublisher body, String contentType) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : body);
        if (contentType != null) {
            builder.header("Content-Type", contentType);
        }
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (forwardedFor != null) {
            builder.header("X-Forwarded-For", forwardedFor);
        }
        try {
            HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            JsonNode node = null;
            String type = response.headers().firstValue("Content-Type").orElse("");
            if (type.contains("json") && !response.body().isEmpty()) {
                node = JSON.readTree(response.body());
            }
            return new Response(response.statusCode(), node, response.headers().firstValue("Location").orElse(null));
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(method + " " + path + " failed", e);
        }
    }
}

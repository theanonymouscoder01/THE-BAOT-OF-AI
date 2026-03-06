import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;

public class ChatBotService {

    // ── API keys (can also be supplied via environment variables) ────
    private static final String GROQ_API_KEY   = System.getenv().getOrDefault("GROQ_API_KEY",
            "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");
    private static final String SERPER_API_KEY = System.getenv().getOrDefault("SERPER_API_KEY",
            "6edb8991f38302a8699b385c2a02e82b95940ba4");

    private static final String GROQ_URL   = "https://api.groq.com/openai/v1/chat/completions";
    private static final String SERPER_URL = "https://google.serper.dev/search";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public String sendMessage(String userMessage) throws Exception {
        String searchData;
        try {
            searchData = searchGoogle(userMessage);
        } catch (Exception e) {
            searchData = "Search unavailable.";
        }

        String escapedUserMsg   = escapeForJson(userMessage);
        String escapedSearchCtx = escapeForJson(
                searchData.length() > 2500 ? searchData.substring(0, 2500) : searchData
        );

        String jsonPayload = "{"
                + "\"model\": \"llama-3.1-8b-instant\","
                + "\"messages\": ["
                + "  {\"role\": \"system\", \"content\": \"Today's date is " + LocalDate.now() + ". You are a helpful, concise AI assistant."
                + " Use the following Google Search results as context to give accurate, up-to-date answers."
                + " Search context: " + escapedSearchCtx + "\"},"
                + "  {\"role\": \"user\", \"content\": \"" + escapedUserMsg + "\"}"
                + "],"
                + "\"max_tokens\": 600,"
                + "\"temperature\": 0.7"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + GROQ_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return extractContent(response.body());
        } else {
            System.err.println("Groq Error [" + response.statusCode() + "]: " + response.body());
            return "API Error " + response.statusCode() + ". Check VS Code terminal for details.";
        }
    }

    private String searchGoogle(String query) throws Exception {
        String jsonBody = "{\"q\": \"" + escapeForJson(query) + "\", \"num\": 5}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SERPER_URL))
                .header("X-API-KEY", SERPER_API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(15))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200 ? response.body() : "Search failed.";
    }

    private String extractContent(String json) {
        try {
            String marker = "\"content\":\"";
            int start = json.indexOf(marker);
            if (start == -1) {
                marker = "\"content\": \"";
                start = json.indexOf(marker);
            }
            if (start == -1) return "Could not parse response.";
            start += marker.length();

            StringBuilder sb = new StringBuilder();
            for (int i = start; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '\\' && i + 1 < json.length()) {
                    char next = json.charAt(i + 1);
                    switch (next) {
                        case 'n'  -> { sb.append('\n'); i++; }
                        case 't'  -> { sb.append('\t'); i++; }
                        case '"'  -> { sb.append('"');  i++; }
                        case '\\' -> { sb.append('\\'); i++; }
                        default   -> sb.append(c);
                    }
                } else if (c == '"') {
                    break;
                } else {
                    sb.append(c);
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return "Response received but could not be parsed.";
        }
    }

    private String escapeForJson(String input) {
        if (input == null) return "";
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

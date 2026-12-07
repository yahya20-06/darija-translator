package com.example.translator;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LlmTranslationService {

    private static final String API_KEY = "GEMINI_API_kEY";
    private static final String MODEL_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String translateToDarija(String text, String sourceLang) throws Exception {
        if (API_KEY == null || API_KEY.isBlank() || " ".equals(API_KEY)) {
            throw new IllegalStateException("API_KEY is not set in LlmTranslationService.java.");
        }

        String lang = (sourceLang == null || sourceLang.isBlank()) ? "auto-detected language" : sourceLang.trim();
        String prompt = "Translate the following " + lang
                + " text into natural Moroccan Darija. Return ONLY the translated Darija text, with no explanations or extra text:\n"
                + text;

        String jsonBody = "{\"contents\":[{\"parts\":[{\"text\":" + escapeJson(prompt) + "}]}]}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(MODEL_URL + API_KEY.trim()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("LLM API error (" + response.statusCode() + "): " + response.body());
        }

        return extractFirstTextCandidate(response.body());
    }

    private String extractFirstTextCandidate(String jsonResponse) {
        String marker = "\"text\":";
        int markerIndex = jsonResponse.indexOf(marker);
        if (markerIndex == -1) {
            throw new RuntimeException("Unexpected Gemini response format: " + jsonResponse);
        }

        int quoteStart = jsonResponse.indexOf('"', markerIndex + marker.length());
        if (quoteStart == -1) {
            throw new RuntimeException("Could not find start of text field in Gemini response.");
        }

        StringBuilder out = new StringBuilder();
        boolean escaping = false;

        for (int i = quoteStart + 1; i < jsonResponse.length(); i++) {
            char c = jsonResponse.charAt(i);
            if (escaping) {
                switch (c) {
                    case '"':
                        out.append('"');
                        break;
                    case '\\':
                        out.append('\\');
                        break;
                    case 'n':
                        out.append('\n');
                        break;
                    case 'r':
                        out.append('\r');
                        break;
                    case 't':
                        out.append('\t');
                        break;
                    case 'u':
                        if (i + 4 < jsonResponse.length()) {
                            String hex = jsonResponse.substring(i + 1, i + 5);
                            out.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                        break;
                    default:
                        out.append(c);
                        break;
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '"') {
                return out.toString().trim();
            } else {
                out.append(c);
            }
        }

        throw new RuntimeException("Unterminated text string in Gemini response.");
    }

    private String escapeJson(String value) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
package com.ai_study_assistant.aiweb.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.stereotype.Service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

@Service
public class GeminiChatService {

    private static final String API_KEY = "AIzaSyBKLEQHEKmK8yYM3Dif2xjk-nxTG07fm1Q";
    private static final String MODEL_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    public String askGemini(String question) {
        try {
            // Request payload
            String jsonInput = """
                    {
                      "contents": [
                        {
                          "parts": [
                            { "text": "%s" }
                          ]
                        }
                      ]
                    }
                    """.formatted(question);

            // Make API request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(MODEL_URL + API_KEY))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonInput))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            String responseBody = response.body();
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();

            // Handle valid response
            if (json.has("candidates")) {
                String raw = json.getAsJsonArray("candidates")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("content")
                        .getAsJsonArray("parts")
                        .get(0).getAsJsonObject()
                        .get("text").getAsString()
                        .trim();

                return formatGeminiResponse(raw);
            }

            // Handle API errors
            if (json.has("error")) {
                return "⚠️ API Error: " +
                        json.getAsJsonObject("error")
                        .get("message").getAsString();
            }

            return "⚠️ Unexpected response: " + responseBody;

        } catch (IOException | InterruptedException e) {
            return "⚠️ Network error: " + e.getMessage();
        }
    }

    // ------------------------------------------------------------------
    // 🔥 FORMATTER → turns Gemini messy markdown into clean readable text
    // ------------------------------------------------------------------
    private String formatGeminiResponse(String raw) {

        // Remove markdown garbage
        String cleaned = raw.replaceAll("###", "")
                .replaceAll("####", "")
                .replaceAll("\\*\\*", "")
                .replaceAll("---", "")
                .replaceAll("\\r", "")
                .trim();

        String[] lines = cleaned.split("\\n");

        StringBuilder out = new StringBuilder();
        boolean inCode = false;
        int count = 1;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // CODE BLOCK START / END
            if (line.startsWith("```")) {
                inCode = !inCode;
                out.append("\n```java\n");
                continue;
            }

            // Inside code → print raw
            if (inCode) {
                out.append(line).append("\n");
                continue;
            }

            // Numbered points (1., 2., 3.)
            if (line.matches("^\\d+\\.\\s.*")) {
                out.append(count++).append(". ")
                        .append(line.replaceFirst("^\\d+\\.\\s", ""))
                        .append("\n");
                continue;
            }

            // Normal paragraphs
            out.append(line).append("\n\n");
        }

        return out.toString().trim();
    }
}

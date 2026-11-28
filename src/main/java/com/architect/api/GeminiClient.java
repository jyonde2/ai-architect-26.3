package com.architect.api;

import com.architect.config.ArchitectConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class GeminiClient {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public CompletableFuture<JsonObject> generateBlueprint(String userPrompt) {
        String apiKey = ArchitectConfig.apiKey.trim();
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        JsonObject payload = new JsonObject();

        JsonObject sysInst = new JsonObject();
        JsonArray sysParts = new JsonArray();
        JsonObject sysText = new JsonObject();
        sysText.addProperty("text", ArchitectPrompt.SYSTEM_INSTRUCTION);
        sysParts.add(sysText);
        sysInst.add("parts", sysParts);
        payload.add("system_instruction", sysInst);

        JsonArray contents = new JsonArray();
        JsonObject userContent = new JsonObject();
        JsonArray userParts = new JsonArray();
        JsonObject userText = new JsonObject();
        userText.addProperty("text", userPrompt);
        userParts.add(userText);
        userContent.add("parts", userParts);
        contents.add(userContent);
        payload.add("contents", contents);

        JsonObject genConfig = new JsonObject();
        genConfig.addProperty("responseMimeType", "application/json");
        payload.add("generationConfig", genConfig);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(endpoint))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
            .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
            .thenApply(response -> {
                if (response.statusCode() != 200) {
                    throw new RuntimeException("Gemini API Hatasi (" + response.statusCode() + "): " + response.body());
                }
                JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
                String rawJson = root.getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString();
                return JsonParser.parseString(rawJson).getAsJsonObject();
            });
    }
}
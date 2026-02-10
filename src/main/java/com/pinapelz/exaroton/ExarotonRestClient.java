package com.pinapelz.exaroton;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.time.Duration;


public class ExarotonRestClient {

    public static final String DEFAULT_BASE_URL = "https://api.exaroton.com/v1";

    private final String baseUrl;
    private final String apiToken;
    private final HttpClient http;
    private final Gson gson;

    public ExarotonRestClient(String apiToken) {
        this(DEFAULT_BASE_URL, apiToken);
    }

    public ExarotonRestClient(String baseUrl, String apiToken) {
        if (apiToken == null || apiToken.isBlank()) {
            throw new IllegalArgumentException("Exaroton API token must not be null/blank");
        }
        this.baseUrl = (baseUrl == null || baseUrl.isBlank()) ? DEFAULT_BASE_URL : stripTrailingSlash(baseUrl);
        this.apiToken = apiToken.strip();
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    public ExarotonListServersResponse listServers() throws ExarotonApiException {
        return get("/servers/", ExarotonListServersResponse.class);
    }

    public ExarotonGetServerResponse getServer(String serverId) throws ExarotonApiException {
        if (serverId == null || serverId.isBlank()) {
            throw new IllegalArgumentException("serverId must not be null/blank");
        }
        return get("/servers/" + serverId.strip(), ExarotonGetServerResponse.class);
    }


    public ExarotonEnvelope<String> startServer(String serverId, boolean useOwnCredits) throws ExarotonApiException {
        if (serverId == null || serverId.isBlank()) {
            throw new IllegalArgumentException("serverId must not be null/blank");
        }
        String jsonBody = gson.toJson(new StartServerBody(useOwnCredits));
        return post("/servers/" + serverId.strip() + "/start/", jsonBody, ExarotonEnvelope.class);
    }

    private record StartServerBody(boolean useOwnCredits) {
    }

    private <T> T get(String path, Class<T> responseType) throws ExarotonApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + apiToken)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExarotonApiException("Failed to call exaroton API", e);
        }

        int status = response.statusCode();
        String body = response.body();

        if (status < 200 || status >= 300) {
            // Try to parse the standard error envelope.
            String apiError = null;
            try {
                ExarotonEnvelope<?> env = gson.fromJson(body, ExarotonEnvelope.class);
                if (env != null && env.error != null) apiError = env.error;
            } catch (Exception ignored) {
            }
            throw new ExarotonApiException("exaroton API HTTP " + status + (apiError != null ? (": " + apiError) : ""));
        }

        try {
            T parsed = gson.fromJson(body, responseType);
            if (parsed == null) {
                throw new ExarotonApiException("Empty exaroton API response");
            }
            if (parsed instanceof ExarotonEnvelope<?> env) {
                if (!env.success) {
                    throw new ExarotonApiException("exaroton API error: " + env.error);
                }
            }
            return parsed;
        } catch (JsonSyntaxException e) {
            throw new ExarotonApiException("Failed to parse exaroton API JSON", e);
        }
    }

    private <T> T post(String path, String jsonBody, Class<T> responseType) throws ExarotonApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + apiToken)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(jsonBody != null ? jsonBody : "{}"))
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExarotonApiException("Failed to call exaroton API", e);
        }

        int status = response.statusCode();
        String body = response.body();

        if (status < 200 || status >= 300) {
            String apiError = null;
            try {
                ExarotonEnvelope<?> env = gson.fromJson(body, ExarotonEnvelope.class);
                if (env != null && env.error != null) apiError = env.error;
            } catch (Exception ignored) {
            }
            throw new ExarotonApiException("exaroton API HTTP " + status + (apiError != null ? (": " + apiError) : ""));
        }

        try {
            T parsed = gson.fromJson(body, responseType);
            if (parsed == null) {
                throw new ExarotonApiException("Empty exaroton API response");
            }
            if (parsed instanceof ExarotonEnvelope<?> env) {
                if (!env.success) {
                    throw new ExarotonApiException("exaroton API error: " + env.error);
                }
            }
            return parsed;
        } catch (JsonSyntaxException e) {
            throw new ExarotonApiException("Failed to parse exaroton API JSON", e);
        }
    }

    private static String stripTrailingSlash(String s) {
        String out = s.strip();
        while (out.endsWith("/")) out = out.substring(0, out.length() - 1);
        return out;
    }
}

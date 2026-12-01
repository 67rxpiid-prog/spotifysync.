package com.spotifysync;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Spotify login using OAuth "Authorization Code with PKCE" -- no client secret
 * needed. Opens the user's browser, runs a tiny local web server to catch the
 * redirect, then exchanges the code for tokens.
 */
public class SpotifyAuth {
    private static final String REDIRECT_URI = "http://127.0.0.1:53134/callback";
    private static final String SCOPES = "user-read-currently-playing user-read-playback-state user-modify-playback-state";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    public static CompletableFuture<Boolean> login(Config config) {
        CompletableFuture<Boolean> result = new CompletableFuture<>();
        if (config.clientId.isBlank()) {
            Log.chat("No Client ID set. Use /spotifysync setclientid <id> first.");
            result.complete(false);
            return result;
        }
        try {
            String verifier = randomVerifier();
            String challenge = challenge(verifier);

            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 53134), 0);
            server.createContext("/callback", exchange -> {
                String query = exchange.getRequestURI().getQuery();
                String code = query == null ? null : paramValue(query, "code");
                String html = code != null
                        ? "<html><body>Spotify connected. You can close this tab.</body></html>"
                        : "<html><body>Login failed or was cancelled. You can close this tab.</body></html>";
                byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
                server.stop(0);

                if (code == null) {
                    Log.chat("Spotify login failed or was cancelled.");
                    result.complete(false);
                    return;
                }
                exchangeCode(config, code, verifier)
                        .thenAccept(result::complete)
                        .exceptionally(ex -> { ex.printStackTrace(); result.complete(false); return null; });
            });
            server.start();

            String url = "https://accounts.spotify.com/authorize"
                    + "?client_id=" + enc(config.clientId)
                    + "&response_type=code"
                    + "&redirect_uri=" + enc(REDIRECT_URI)
                    + "&code_challenge_method=S256"
                    + "&code_challenge=" + enc(challenge)
                    + "&scope=" + enc(SCOPES);

            Desktop.getDesktop().browse(new URI(url));
            Log.chat("Opened your browser to log in to Spotify...");
        } catch (Exception e) {
            e.printStackTrace();
            result.complete(false);
        }
        return result;
    }

    private static CompletableFuture<Boolean> exchangeCode(Config config, String code, String verifier) {
        String body = "grant_type=authorization_code"
                + "&code=" + enc(code)
                + "&redirect_uri=" + enc(REDIRECT_URI)
                + "&client_id=" + enc(config.clientId)
                + "&code_verifier=" + enc(verifier);

        HttpRequest req = HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(resp -> {
            if (resp.statusCode() != 200) {
                Log.chat("Spotify login failed (" + resp.statusCode() + ").");
                return false;
            }
            JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
            applyTokenResponse(config, json);
            config.save();
            Log.chat("Spotify connected.");
            return true;
        });
    }

    /** Makes sure the access token is valid, refreshing it first if needed. */
    public static CompletableFuture<Boolean> ensureFreshToken(Config config) {
        if (config.refreshToken.isBlank()) return CompletableFuture.completedFuture(false);
        if (System.currentTimeMillis() < config.accessTokenExpiresAt - 10_000) {
            return CompletableFuture.completedFuture(true);
        }
        String body = "grant_type=refresh_token"
                + "&refresh_token=" + enc(config.refreshToken)
                + "&client_id=" + enc(config.clientId);

        HttpRequest req = HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(resp -> {
            if (resp.statusCode() != 200) return false;
            JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
            applyTokenResponse(config, json);
            config.save();
            return true;
        });
    }

    private static void applyTokenResponse(Config config, JsonObject json) {
        config.accessToken = json.get("access_token").getAsString();
        config.accessTokenExpiresAt = System.currentTimeMillis() + json.get("expires_in").getAsLong() * 1000L;
        if (json.has("refresh_token")) {
            config.refreshToken = json.get("refresh_token").getAsString();
        }
    }

    private static String randomVerifier() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String challenge(String verifier) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(verifier.getBytes(StandardCharsets.US_ASCII));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    private static String paramValue(String query, String key) {
        for (String part : query.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) return kv[1];
        }
        return null;
    }
}

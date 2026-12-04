package com.finpro.frontend.net;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.util.ArrayList;
import java.util.List;

public class BackendClient {
    public interface Callback {
        void done(boolean ok, String message);
    }

    public interface BoardCallback {
        void done(boolean ok, String message, List<ScoreEntry> entries);
    }

    public record ScoreEntry(String playerName, String username, int goals, int assists) { }

    private interface Handler {
        void handle(int status, String text);
    }

    private interface Failure {
        void fail(String message);
    }

    private static final String DEFAULT_URL = "http://localhost:8080";
    private static final int TIMEOUT_MS = 5000;
    private static final String OFFLINE = "Tidak bisa terhubung ke server";
    private static final String INVALID = "Respons server tidak valid";

    private final String baseUrl;
    private String token;
    private String username;

    public BackendClient() {
        String env = System.getenv("FINPRO_BACKEND_URL");
        baseUrl = env == null || env.isBlank() ? DEFAULT_URL : env.trim();
    }

    public boolean isLoggedIn() { return token != null; }

    public String getUsername() { return username; }

    public void logout() {
        token = null;
        username = null;
    }

    public void login(String user, String pass, Callback cb) { auth("/api/auth/login", user, pass, cb); }

    public void register(String user, String pass, Callback cb) { auth("/api/auth/register", user, pass, cb); }

    public void submitScore(String playerName, int goals, int assists, Callback cb) {
        if (!isLoggedIn()) {
            cb.done(false, "Belum login");
            return;
        }
        String body = "{\"playerName\":" + quote(playerName) + ",\"goals\":" + goals + ",\"assists\":" + assists + "}";
        send("POST", "/api/scores", body, true, (status, text) -> {
            if (status == 201) {
                cb.done(true, "Score tersimpan ke leaderboard");
            } else if (status == 401) {
                logout();
                cb.done(false, "Sesi habis, silakan login ulang");
            } else {
                cb.done(false, errorMessage(status, text));
            }
        }, msg -> cb.done(false, msg));
    }

    public void leaderboard(int limit, BoardCallback cb) {
        send("GET", "/api/scores/leaderboard?limit=" + limit, null, false, (status, text) -> {
            if (status != 200) {
                cb.done(false, errorMessage(status, text), List.of());
                return;
            }
            try {
                List<ScoreEntry> list = new ArrayList<>();
                JsonValue array = new JsonReader().parse(text);
                for (JsonValue e = array.child; e != null; e = e.next) {
                    list.add(new ScoreEntry(
                            e.getString("playerName", ""),
                            e.getString("username", ""),
                            e.getInt("goals", 0),
                            e.getInt("assists", 0)));
                }
                cb.done(true, "", list);
            } catch (RuntimeException ex) {
                cb.done(false, INVALID, List.of());
            }
        }, msg -> cb.done(false, msg, List.of()));
    }

    private void auth(String path, String user, String pass, Callback cb) {
        String body = "{\"username\":" + quote(user) + ",\"password\":" + quote(pass) + "}";
        send("POST", path, body, false, (status, text) -> {
            if (status != 200 && status != 201) {
                cb.done(false, errorMessage(status, text));
                return;
            }
            try {
                JsonValue json = new JsonReader().parse(text);
                token = json.getString("token");
                username = json.getString("username");
                cb.done(true, "Berhasil masuk sebagai " + username);
            } catch (RuntimeException ex) {
                cb.done(false, INVALID);
            }
        }, msg -> cb.done(false, msg));
    }

    private void send(String method, String path, String body, boolean authorized, Handler onResponse, Failure onFailure) {
        Net.HttpRequest request = new Net.HttpRequest(method);
        request.setUrl(baseUrl + path);
        request.setTimeOut(TIMEOUT_MS);
        if (body != null) {
            request.setHeader("Content-Type", "application/json");
            request.setContent(body);
        }
        if (authorized && token != null) {
            request.setHeader("Authorization", "Bearer " + token);
        }
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String text = response.getResultAsString();
                Gdx.app.postRunnable(() -> onResponse.handle(status, text));
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> onFailure.fail(OFFLINE));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> onFailure.fail(OFFLINE));
            }
        });
    }

    private static String errorMessage(int status, String text) {
        try {
            JsonValue json = new JsonReader().parse(text);
            JsonValue fields = json.get("fields");
            if (fields != null && fields.child != null) {
                return fields.child.asString();
            }
            String error = json.getString("error", null);
            if (error != null) {
                return error;
            }
        } catch (RuntimeException ignored) {
            return "Server error (" + status + ")";
        }
        return "Server error (" + status + ")";
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 32) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}

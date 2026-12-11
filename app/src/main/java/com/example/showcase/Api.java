package com.example.showcase;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

final class Api {

    static final class Response {
        final int code;
        final String body;
        final String sessionCookie;

        Response(int code, String body, String sessionCookie) {
            this.code = code;
            this.body = body;
            this.sessionCookie = sessionCookie;
        }

        String field(String key) {
            try {
                return new JSONObject(body).optString(key);
            } catch (Exception e) {
                return "";
            }
        }
    }

    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final Handler main = new Handler(Looper.getMainLooper());

    void call(String url, JSONObject body, String cookie, Consumer<Response> ok, Consumer<IOException> failed) {
        pool.execute(() -> {
            try {
                Response r = send(url, body, cookie);
                main.post(() -> ok.accept(r));
            } catch (IOException e) {
                main.post(() -> failed.accept(e));
            }
        });
    }

    private static Response send(String url, JSONObject body, String cookie) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
            c.setUseCaches(false);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("Accept", "application/json");
            if (cookie != null) c.setRequestProperty("Cookie", cookie);
            if (body != null) {
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                try (OutputStream out = c.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = c.getResponseCode();
            String text = read(code >= 400 ? c.getErrorStream() : c.getInputStream());
            return new Response(code, text, sessionCookie(c.getHeaderFields()));
        } finally {
            c.disconnect();
        }
    }

    private static String sessionCookie(Map<String, List<String>> headers) {
        for (Map.Entry<String, List<String>> h : headers.entrySet()) {
            if (h.getKey() == null || !h.getKey().equalsIgnoreCase("Set-Cookie")) continue;
            for (String value : h.getValue()) {
                String pair = value.split(";", 2)[0].trim();
                if (pair.startsWith("session=") && pair.length() > "session=".length()) return pair;
            }
        }
        return null;
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream s = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = s.read(buf)) != -1; ) out.write(buf, 0, n);
            return out.toString("UTF-8");
        }
    }
}
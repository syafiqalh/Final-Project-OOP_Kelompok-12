package com.kelompok12.frontend.leaderboard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScoreboardFacade {
    private final String baseUrl;
    private final JsonReader jsonReader = new JsonReader();

    public ScoreboardFacade(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            this.baseUrl = "http://localhost:8080";
        } else {
            this.baseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
        }
    }

    public void submitScore(ScoreEntry entry, Consumer<Boolean> onComplete) {
        if (entry == null) {
            entry = new ScoreEntry("Anonymous", 0, 1, 0f);
        }

        Net.HttpRequest request = new HttpRequestBuilder()
            .newRequest()
            .method(Net.HttpMethods.POST)
            .url(baseUrl + "/api/leaderboard")
            .timeout(10000)
            .header("Content-Type", "application/json")
            .content(entry.toJson())
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                boolean success = status >= 200 && status < 300;
                Gdx.app.postRunnable(() -> {
                    if (onComplete != null) {
                        onComplete.accept(success);
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                System.err.println("HTTP failed: " + t);
                t.printStackTrace();
                Gdx.app.postRunnable(() -> {
                    if (onComplete != null) {
                        onComplete.accept(false);
                    }
                });
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> {
                    if (onComplete != null) {
                        onComplete.accept(false);
                    }
                });
            }
        });
    }

    public void fetchTop5Entries(Consumer<List<ScoreEntry>> onSuccess, Consumer<String> onError) {
        Net.HttpRequest request = new HttpRequestBuilder()
            .newRequest()
            .method(Net.HttpMethods.GET)
            .url(baseUrl + "/api/leaderboard/top5")
            .timeout(10000)
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int status = httpResponse.getStatus().getStatusCode();
                String rawBody = httpResponse.getResultAsString();

                Gdx.app.postRunnable(() -> {
                    if (status < 200 || status >= 300 || rawBody == null) {
                        if (onError != null) {
                            onError.accept("Gagal ambil Top 5 (HTTP " + status + ")");
                        }
                        return;
                    }

                    try {
                        JsonValue root = jsonReader.parse(rawBody);
                        List<ScoreEntry> entries = new ArrayList<>();
                        for (JsonValue item : root) {
                            String name = item.getString("playerName", "Anonymous");
                            int score = item.getInt("score", 0);
                            int wave = item.getInt("waveReached", 0);
                            float timeLeft = item.getFloat("timeRemainingSeconds", 0f);
                            entries.add(new ScoreEntry(name, score, wave, timeLeft));
                        }
                        if (onSuccess != null) {
                            onSuccess.accept(entries);
                        }
                    } catch (Exception e) {
                        if (onError != null) {
                            onError.accept("Gagal parse JSON leaderboard");
                        }
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> {
                    if (onError != null) {
                        onError.accept("Tidak bisa terhubung ke backend");
                    }
                });
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> {
                    if (onError != null) {
                        onError.accept("Request dibatalkan");
                    }
                });
            }
        });
    }
}

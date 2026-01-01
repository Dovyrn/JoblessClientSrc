package dev.dov.jobless.client.managers.spotify;

import com.sun.net.httpserver.HttpServer;
import dev.dov.jobless.client.Client;
import lombok.experimental.UtilityClass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.Component;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import org.json.JSONObject;

import java.awt.*;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@UtilityClass
public class SpotifyUtil {

    private static final URI tokenUri = URI.create("https://accounts.spotify.com/api/token");

    public <T> void sendAsyncRequest(
            Object requestKey,
            HttpRequest request,
            HttpResponse.BodyHandler<T> bodyHandler,
            Consumer<HttpResponse<T>> responseConsumer,
            Consumer<Throwable> exceptionConsumer
    ) {
        SpotifyManager spotifyManager = Client.getInstance().getSpotifyManager();

        if (spotifyManager.getRequests().contains(requestKey)) {
            return;
        }

        spotifyManager.getRequests().add(requestKey);

        spotifyManager.getHttpClient().sendAsync(request, bodyHandler)
                .thenAccept(response -> {
                    try {
                        responseConsumer.accept(response);
                    } catch (Exception e) {
                        exceptionConsumer.accept(e);
                    } finally {
                        spotifyManager.getRequests().remove(requestKey);
                    }
                })
                .exceptionally(exception -> {
                    try {
                        exceptionConsumer.accept(exception);
                    } finally {
                        spotifyManager.getRequests().remove(requestKey);
                    }
                    return null;
                });
    }


    public CompletableFuture<String> getRefreshToken() throws Exception {
        SpotifyManager spotifyManager = Client.getInstance().getSpotifyManager();

        CompletableFuture<String> future = new CompletableFuture<>();
        HttpServer server = HttpServer.create(new InetSocketAddress(3000), 0);

        server.createContext(spotifyManager.getRedirectPath(), exchange -> {
            try {
                String code = exchange.getRequestURI().getQuery().split("code=")[1];
                String resp = "Authorization successful. You can close this window.";
                exchange.sendResponseHeaders(200, resp.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resp.getBytes());
                }

                String auth = Base64.getEncoder().encodeToString(spotifyManager.getCreds().getBytes());
                String body = "grant_type=authorization_code&code=" + URLEncoder.encode(code, StandardCharsets.UTF_8)
                        + "&redirect_uri=" + URLEncoder.encode(spotifyManager.getRedirectURI(), StandardCharsets.UTF_8);
                HttpRequest request = HttpRequest.newBuilder().uri(tokenUri)
                        .header("Authorization", "Basic " + auth).header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build();

                sendAsyncRequest(
                        "getRefreshToken",
                        request,
                        HttpResponse.BodyHandlers.ofString(),
                        res -> {
                            future.complete(new JSONObject(res.body()).getString("refresh_token"));
                            server.stop(0);
                        },
                        ex -> {
                            future.completeExceptionally(ex);
                            server.stop(0);
                        }
                );
            } catch (Exception e) {
                future.completeExceptionally(e);
                server.stop(0);
            }
        });
        server.start();
        String authUrl = "https://accounts.spotify.com/authorize?response_type=code"
                + "&client_id=" + spotifyManager.getCreds().split(":")[0]
                + "&redirect_uri=" + URLEncoder.encode(spotifyManager.getRedirectURI(), StandardCharsets.UTF_8)
                + "&scope=user-read-currently-playing";
        try {
            Desktop.getDesktop().browse(new URI(authUrl));
        } catch (HeadlessException e) {
            Text a = Text.literal("Click here to authenticate").setStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL,authUrl)));

            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(a);
        }
        return future;
    }

    public CompletableFuture<String> getAccessToken(String refreshToken) {
        SpotifyManager sm = Client.getInstance().getSpotifyManager();
        HttpRequest req = HttpRequest.newBuilder().uri(tokenUri)
                .header("Authorization", "Basic " + Base64.getEncoder().encodeToString(sm.getCreds().getBytes()))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=refresh_token&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8)))
                .build();

        CompletableFuture<String> future = new CompletableFuture<>();

        sendAsyncRequest(
                "getAccessToken",
                req,
                HttpResponse.BodyHandlers.ofString(),
                res -> future.complete(new JSONObject(res.body()).getString("access_token")),
                future::completeExceptionally
        );

        return future;
    }

    public CompletableFuture<Song> getCurrent(String accessToken) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.spotify.com/v1/me/player/currently-playing"))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        CompletableFuture<Song> future = new CompletableFuture<>();

        sendAsyncRequest(
                "getCurrent",
                request,
                HttpResponse.BodyHandlers.ofString(),
                response -> {
                    if (response.statusCode() == 204) {
                        future.complete(null);
                        return;
                    }
                    JSONObject obj = new JSONObject(response.body());

                    if (obj.isNull("item")) {
                        future.complete(null);
                        return;
                    }
                    JSONObject item = obj.getJSONObject("item");

                    String name = item.getString("name");
                    String author = item.getJSONArray("artists").getJSONObject(0).getString("name");
                    String id = item.getString("id");
                    int progress = obj.getInt("progress_ms");
                    int duration = item.getInt("duration_ms");
                    boolean playing = obj.getBoolean("is_playing");

                    String coverUrl = item.getJSONObject("album")
                            .getJSONArray("images")
                            .getJSONObject(0)
                            .getString("url");
                    future.complete(new Song(author, name, id, coverUrl, progress, duration, playing));
                },
                e -> {
                    e.printStackTrace();
                    future.complete(null);
                }
        );

        return future;
    }
}

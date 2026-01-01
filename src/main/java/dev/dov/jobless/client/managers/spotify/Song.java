package dev.dov.jobless.client.managers.spotify;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.util.Debugging;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.regex.Matcher;

public record Song(String author, String name, String id, String coverUrl, int progress, int duration, boolean playing) implements Debugging {

    private static final SpotifyManager spotifyManager = Client.getInstance().getSpotifyManager();

    public NavigableMap<Integer,String> getLyrics() {
        NavigableMap<Integer, String> cached = spotifyManager.getLyricsCache().getIfPresent(this);
        if (cached != null) return cached;
        if (spotifyManager.getRequests().contains(this)) return Collections.emptyNavigableMap();

        try {
            String author = URLEncoder.encode(this.author, StandardCharsets.UTF_8);
            String name = URLEncoder.encode(this.name, StandardCharsets.UTF_8);
            URI uri = URI.create(String.format("%s?artist_name=%s&track_name=%s", spotifyManager.getLyricsUrl(), author, name));
            HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();

            SpotifyUtil.sendAsyncRequest(
                    this,
                    request,
                    HttpResponse.BodyHandlers.ofString(),
                    response -> {
                        if (response.statusCode() == 200) {
                            NavigableMap<Integer, String> map = parseLyrics(response.body());
                            spotifyManager.getLyricsCache().put(this, map);
                        }
                    },
                    exception -> {}
            );
        } catch (Exception ignored) {}

        return Collections.emptyNavigableMap();
    }

    public NativeImageBackedTexture getCover() {
        NativeImageBackedTexture cached = spotifyManager.getCoverCache().getIfPresent(this);
        if (cached != null) return cached;
        if (spotifyManager.getRequests().contains(this)) return null;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(coverUrl))
                    .GET()
                    .build();

            SpotifyUtil.sendAsyncRequest(
                    this,
                    request,
                    HttpResponse.BodyHandlers.ofInputStream(),
                    response -> {
                        if (response.statusCode() != 200) {
                            spotifyManager.getCoverCache().put(this, null);
                            return;
                        }

                        try (InputStream inputStream = response.body()) {
                            BufferedImage bufferedImage = ImageIO.read(inputStream);
                            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
                            ImageIO.write(bufferedImage, "PNG", pngOutputStream);
                            ByteArrayInputStream pngInputStream = new ByteArrayInputStream(pngOutputStream.toByteArray());
                            NativeImage image = NativeImage.read(pngInputStream);
                            spotifyManager.getCoverCache().put(this, new NativeImageBackedTexture(image));
                        } catch (Exception e) {
                            spotifyManager.getCoverCache().put(this, null);
                        }
                    },
                    e -> spotifyManager.getCoverCache().put(this, null)
            );
        } catch (Exception ignored) {}

        return null;
    }

    private NavigableMap<Integer, String> parseLyrics(String responseBody) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        JSONArray jsonArray = new JSONArray(responseBody);
        if (!jsonArray.isEmpty()) {
            JSONObject data = jsonArray.getJSONObject(0);
            if (data.has("syncedLyrics") && !data.isNull("syncedLyrics")) {
                String syncedLyrics = data.getString("syncedLyrics");
                Matcher matcher = spotifyManager.getLyricsPattern().matcher(syncedLyrics);
                while (matcher.find()) {
                    String lyric = matcher.group(4).trim();
                    if (!lyric.isEmpty()) map.put(parseTimestamp(matcher), lyric);
                }
            }
        }
        return map;
    }

    private int parseTimestamp(Matcher matcher) {
        int min = Integer.parseInt(matcher.group(1));
        int sec = Integer.parseInt(matcher.group(2));
        String msStr = matcher.group(3);
        int ms = Integer.parseInt(msStr);
        if (msStr.length() == 2) ms *= 10;
        return min * 60_000 + sec * 1000 + ms;
    }

    public Map.Entry<Integer, String> getLyric(int millis, int offset) {
        NavigableMap<Integer, String> lyrics = getLyrics();
        Map.Entry<Integer, String> entry = lyrics.floorEntry(millis);
        if (entry == null) entry = lyrics.firstEntry();
        if (entry == null) return null;

        if (offset > 0) {
            for (int i = 0; i < offset; i++) {
                entry = lyrics.higherEntry(entry.getKey());
                if (entry == null) return null;
            }
        } else if (offset < 0) {
            for (int i = 0; i < -offset; i++) {
                entry = lyrics.lowerEntry(entry.getKey());
                if (entry == null) return null;
            }
        }

        return entry;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song other)) return false;
        return this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}

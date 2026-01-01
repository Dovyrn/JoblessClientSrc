package dev.dov.jobless.client.managers.spotify;


import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.dov.jobless.client.util.impl.useful.Pair;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.texture.NativeImageBackedTexture;

import java.net.http.HttpClient;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class SpotifyManager {

    @Getter
    private final String lyricsUrl = "https://lrclib.net/api/search";
    @Getter
    private final Pattern lyricsPattern =
            Pattern.compile("\\[(\\d{2}):(\\d{2})\\.(\\d{2,3})]\\s*(.*?)(?=\\n|\\[|$)");
    @Getter
    private final HttpClient httpClient = HttpClient.newHttpClient();
    @Getter
    private final String redirectURI = "http://127.0.0.1:3000/callback";
    @Getter
    private final String redirectPath = "/callback";
    @Getter
    public final String creds = "133519368a054c8f82adc161f7b7d446:8768f9d7679444d0ac37fe196da36c60";
    @Getter
    @Setter
    private Pair<String, Long> accessToken;
    @Getter
    @Setter
    private String refreshToken;
    @Getter
    private final Cache<Song, NavigableMap<Integer, String>> lyricsCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterAccess(60,TimeUnit.MINUTES)
            .build();
    @Getter
    private final Cache<Song, NativeImageBackedTexture> coverCache = CacheBuilder.newBuilder()
            .maximumSize(100)
            .expireAfterAccess(60,TimeUnit.MINUTES)
            .build();
    @Getter
    private final Set<Object> requests = Collections.synchronizedSet(new HashSet<>());


    public boolean isTokenExpired() {
        if (accessToken == null) {
            return true;
        }
        return (accessToken.getSecond() + TimeUnit.MINUTES.toMillis(55)) < System.currentTimeMillis();
    }
}

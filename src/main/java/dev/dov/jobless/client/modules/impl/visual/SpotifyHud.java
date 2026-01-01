package dev.dov.jobless.client.modules.impl.visual;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.Render2dEvent;
import dev.dov.jobless.client.events.impl.TickEvent;
import dev.dov.jobless.client.managers.spotify.Song;
import dev.dov.jobless.client.managers.spotify.SpotifyManager;
import dev.dov.jobless.client.managers.spotify.SpotifyUtil;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.api.HudModule;
import dev.dov.jobless.client.modules.api.settings.impl.BooleanSetting;
import dev.dov.jobless.client.modules.api.settings.impl.IntSetting;
import dev.dov.jobless.client.modules.api.settings.impl.ModeSetting;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.render.shader.api.GLShaders;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import dev.dov.jobless.client.util.impl.useful.Pair;
import lombok.Getter;
import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.util.Identifier;
import org.joml.Vector2f;

import java.awt.*;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;


public class SpotifyHud extends HudModule {

    private final ModeSetting<Mode> mode = new ModeSetting<>(this,"Mode",Mode.COMPACT);
    enum Mode {
        COMPACT;
    }
    private Song song;
    private long lastSync;

    @Getter
    private final IntSetting sync = new IntSetting(this,"Sync Cooldown",1,30,5);
    @Getter
    private final BooleanSetting lyrics = new BooleanSetting(this,"Lyrics",true);

    public SpotifyHud() {
        super("Spotify Hud","Displays your current spotify song", Category.VISUAL,0.05f,0.05f);
    }

    @Override
    protected void onEnable() {
        SpotifyManager spotifyManager = Client.getInstance().getSpotifyManager();
        if (spotifyManager.getRefreshToken() == null) {
            try {
                CompletableFuture<String> stringCompletableFuture = SpotifyUtil.getRefreshToken();
                stringCompletableFuture.thenAccept(spotifyManager::setRefreshToken);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }



    long counter = 0;
    @EventListener
    public void event(TickEvent event) {
        SpotifyManager spotifyManager = Client.getInstance().getSpotifyManager();
        counter++;
        if (spotifyManager.isTokenExpired() && spotifyManager.getRefreshToken() != null) {
            CompletableFuture<String> stringCompletableFuture = SpotifyUtil.getAccessToken(spotifyManager.getRefreshToken());
            stringCompletableFuture.thenAccept(s-> {
                spotifyManager.setAccessToken(new Pair<>(s,System.currentTimeMillis()));
            });
            return;
        }
        if (counter % (sync.getValue() * 20) == 0) {
            sync();
        }

    }

    public void sync() {
        SpotifyManager spotifyManager = Client.getInstance().getSpotifyManager();
        if (!spotifyManager.isTokenExpired() && spotifyManager.getAccessToken() != null) {
            String accessToken = spotifyManager.getAccessToken().getFirst();

            SpotifyUtil.getCurrent(accessToken).thenAccept(song -> {
                if (song == null) return;

                this.song = song;
                this.lastSync = System.currentTimeMillis();

            }).exceptionally(ex -> null);
        }
    }



    @EventListener
    public void event(Render2dEvent event) {
        if (this.song == null) {
            return;
        }
        MatrixStack stack = event.getStack();
        float x = this.getXSetting().getValue() * event.getScaledWidth();
        float y = this.getYSetting().getValue() * event.getScaledHeight();

        long delta = System.currentTimeMillis() - lastSync;
        int progress = song.progress() + (song.playing()?(int)delta:0);

        if (progress < song.duration()) {
            sync();
        }
        switch (mode.getMode()) {
            case COMPACT -> {
                Color missing = new Color(255,255,255,50);
                Render2DEngine.roundedRectangle(stack,x,y,210.67f,106.67f,12,new Color(24,27,33));
                Render2DEngine.roundedRectangle(stack,x+14.67f,y+63,178.67f,3.67f,1.83f,new Color(255,255,255,104));
                Render2DEngine.roundedRectangle(stack,x+14.67f,y+63,178.67f * ((float) progress / song.duration()),3.67f,1.83f,Color.WHITE);

                NativeImageBackedTexture image = song.getCover();
                if (image != null) {
                    Render2DEngine.roundedImage(stack,image.getGlId(),x+10.67f,y+10.67f,28,28,4);
                } else {
                    Render2DEngine.roundedRectangle(stack,x+10.67f,y+10.67f,28,28,4,missing);
                }
                font.getProRounded().render(stack,song.name(),x+42.33f,y+12.33f,10,Color.WHITE.getRGB());
                font.getProRounded().render(stack,song.author(),x+42.67f,y+25,5.67f, new Color(188,188,188).getRGB());

                Map.Entry<Integer,String> a = song.getLyric(progress,0);
                if (a != null) {
                    String[] lines = font.getProRounded().wrap(a.getValue(),7.67f,167.33f);
                    float size = lines.length == 1 ? 8.5f : 7.67f;
                    float lh = font.getProRounded().getLineHeight(size) + 0.67f;
                    float th = lines.length * lh;

                    float y0 = 43 + (15 - th) / 2f;

                    for (int i = 0; i < lines.length; i++) {
                        float x0 = x + 20.33f + (167.33f - font.getProRounded().getWidth(lines[i], size)) / 2f;
                        float y1 = y + y0 + i * lh;
                        font.getProRounded().render(stack, lines[i], x0, y1, size, Color.WHITE.getRGB());
                    }


                } else {
                    String text = "Couldn't find the lyrics.";
                    float x0 = x + (210.67f - font.getProRounded().getWidth(text,6.67f)) / 2f;
                    float y0 = y + 43;
                    font.getProRounded().render(stack,text,x0,y0,6.67f,missing.getRGB());
                }

                font.getProRounded().render(stack,humanizeTime(progress),x + 15.33f,y + 70,6.67f,Color.WHITE.getRGB());
                float x0 = x + (14.67f + 178.67f - 0.67f) - font.getProRounded().getWidth(humanizeTime(song.duration()),6.67f);
                font.getProRounded().render(stack,humanizeTime(song.duration()),x0,y + 70,6.67f,Color.WHITE.getRGB());


                Identifier backward = Identifier.of(Client.MOD_ID,"textures/icons/backward.png");
                Identifier forward = Identifier.of(Client.MOD_ID,"textures/icons/forward.png");
                Identifier play = Identifier.of(Client.MOD_ID,"textures/icons/play.png");
                Identifier pause = Identifier.of(Client.MOD_ID,"textures/icons/pause.png");

                Render2DEngine.image(stack, RenderUtil.getGlId(backward),x+ 70,y + 80,12.33f,12.33f,Color.WHITE);
                Render2DEngine.image(stack,RenderUtil.getGlId(song.playing()?pause:play),x+ 92.67f,y + 75.33f,22.33f,22.33f,Color.WHITE);
                Render2DEngine.image(stack,RenderUtil.getGlId(forward),x+ 125.67f,y + 80.33f,12.33f,12.33f,Color.WHITE);
            }
        }
    }


    private static String humanizeTime(long ms) {
        long h = TimeUnit.MILLISECONDS.toHours(ms);
        ms -= TimeUnit.HOURS.toMillis(h);
        long min = TimeUnit.MILLISECONDS.toMinutes(ms);
        ms -= TimeUnit.MINUTES.toMillis(min);
        long s = TimeUnit.MILLISECONDS.toSeconds(ms);

        if (h > 0) {
            return String.format("%d:%02d:%02d", h, min, s);
        } else if (min > 0) {
            return String.format("%02d:%02d", min, s);
        } else {
            return String.format("0:%02d", s);
        }
    }
}

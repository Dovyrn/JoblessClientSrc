package dev.dov.jobless.client;

import dev.dov.jobless.client.events.api.EventBus;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.Render2dEvent;
import dev.dov.jobless.client.font.Fonts;
import dev.dov.jobless.client.gui.JoblessGui;
import dev.dov.jobless.client.gui.components.theme.Themes;
import dev.dov.jobless.client.managers.*;
import dev.dov.jobless.client.managers.spotify.SpotifyManager;
import dev.dov.jobless.client.render.voxel.api.BaseChunkManager;
import dev.dov.jobless.client.render.voxel.api.BaseVoxelRenderer;
import dev.dov.jobless.client.render.voxel.opengl33.VoxelRenderer33;
import dev.dov.jobless.client.render.voxel.opengl46.VoxelRenderer46;
import dev.dov.jobless.client.util.Debugging;
import dev.dov.jobless.client.util.Globals;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.api.ModInitializer;

public class Client implements ModInitializer, Globals, Debugging {

    public static final String MOD_ID = "jobless";
    @Getter
    private static Client instance;
    @Getter
    private Fonts fonts;
    @Getter
    private EventBus eventBus;
    @Getter
    private ModuleManager moduleManager;
    @Getter
    private RotationManager rotationManager;
    @Getter
    private TargetManager targetManager;
    @Getter
    private JoblessGui clickGui;
    @Getter
    private ShaderManager shaderManager;
    @Getter
    @Setter
    private Themes theme = Themes.BLOSSOM;
    @Getter
    private QueueManager queueManager;
    @Getter
    private SpotifyManager spotifyManager;

    @Getter
    private BaseVoxelRenderer voxelRenderer;

    public static boolean isOpenGL46 = false;

    public BaseChunkManager getChunkManager() {
        return voxelRenderer != null ? voxelRenderer.getChunkManager() : null;
    }

    @Override
    public void onInitialize() {
        instance = this;
        eventBus = new EventBus();
        fonts = new Fonts();
        moduleManager = new ModuleManager();
        rotationManager = new RotationManager();
        targetManager = new TargetManager();
        shaderManager = new ShaderManager();
        clickGui = new JoblessGui();
        queueManager = new QueueManager();
        spotifyManager = new SpotifyManager();

        if (isOpenGL46) {
            voxelRenderer = new VoxelRenderer46();
        } else {
            voxelRenderer = new VoxelRenderer33();
        }

        eventBus.register(this);
    }

    @EventListener
    public void event(Render2dEvent event) {
    }
}
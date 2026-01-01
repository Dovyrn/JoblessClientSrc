package dev.dov.jobless.client.font;

import dev.dov.jobless.client.Client;
import lombok.Getter;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.IOException;

@Getter

public class Fonts implements SimpleSynchronousResourceReloadListener {

    private FontAtlas compact,compactRounded,mono,pro,proRounded,icons;

    public Fonts() {
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(this);

    }

    @Override
    public Identifier getFabricId() {
        return Identifier.of(Client.MOD_ID, "reload_fonts");
    }

    @Override
    public void reload(final ResourceManager manager) {
        try {
            this.compact = new FontAtlas(manager,"compact");
            this.compactRounded = new FontAtlas(manager,"compact_rounded");
            this.mono = new FontAtlas(manager,"mono");
            this.pro = new FontAtlas(manager,"pro");
            this.proRounded = new FontAtlas(manager,"pro_rounded");
            this.icons = new FontAtlas(manager,"icons");
        } catch (final IOException exception) {
            throw new RuntimeException("Couldn't load fonts", exception);
        }
    }
}
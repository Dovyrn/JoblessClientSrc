package dev.dov.jobless.client.util.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.util.Globals;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;

public class RenderUtil implements Globals {

    public static void scissor(float x, float y, float width, float height) {
        final net.minecraft.client.util.Window window = mc.getWindow();
        final double scale = window.getScaleFactor();

        y = window.getScaledHeight() - y;

        x *= (float) scale;
        y *= (float) scale;
        width *= (float) scale;
        height *= (float) scale;

        RenderSystem.enableScissor((int) x, (int) (y - height), (int) width, (int) height);
    }

    public static int getGlId(Identifier texture){
        TextureManager manager = mc.getTextureManager();
        AbstractTexture abstractTexture = manager.getTexture(texture);
        return abstractTexture.getGlId();
    }
}

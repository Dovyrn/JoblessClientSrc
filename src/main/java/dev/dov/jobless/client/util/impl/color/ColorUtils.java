package dev.dov.jobless.client.util.impl.color;


import dev.dov.jobless.client.Client;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public final class ColorUtils {
    public static Color withAlpha(final Color color, final int alpha) {
        int newAlpha = Math.clamp(alpha,0,255);
        return new Color(color.getRed(),color.getGreen(),color.getBlue(),newAlpha);
    }

}
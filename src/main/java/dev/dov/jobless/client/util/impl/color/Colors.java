package dev.dov.jobless.client.util.impl.color;

import java.awt.*;

public enum Colors {
    BACKGROUND(23, 26, 33, 255),
    SECONDARY(18, 20, 25),
    TEXT(255, 255, 255),
    SECONDARY_TEXT(255, 255, 255, 220),
    TRINARY_TEXT(255, 255, 255, 130),
    OVERLAY(0, 0, 0, 50);
    private final Color color;

    Colors(int r, int g, int b, int a) {
        this.color = new Color(r, g, b, a);
    }

    Colors(int r, int g, int b) {
        this.color = new Color(r, g, b, 255);
    }

    public Color get() {
        return color;
    }

    public int getRGB() {
        return color.getRGB();
    }

    public Color getWithAlpha(int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

}
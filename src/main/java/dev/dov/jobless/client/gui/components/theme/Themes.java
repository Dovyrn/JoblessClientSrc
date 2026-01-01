package dev.dov.jobless.client.gui.components.theme;

import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;

@Getter
public enum Themes {

    AUBERGINE("Aubergine", new Color(170, 7, 107), new Color(97, 4, 95), KeyColors.PURPLE, KeyColors.RED),
    AQUA("Aqua", new Color(185, 250, 255), new Color(79, 199, 200), KeyColors.AQUA),
    BANANA("Banana", new Color(253, 236, 177), new Color(255, 255, 255), KeyColors.YELLOW),
    BLEND("Blend", new Color(71, 148, 253), new Color(71, 253, 160), KeyColors.AQUA, KeyColors.LIME),
    BLOSSOM("Blossom", new Color(226, 208, 249), new Color(49, 119, 115), KeyColors.PINK, KeyColors.GRAY),
    BUBBLEGUM("Bubblegum", new Color(243, 145, 216), new Color(152, 165, 243), KeyColors.PINK, KeyColors.PURPLE),
    CANDY_CANE("Candy Cane", new Color(255, 0, 0), new Color(255, 255, 255), KeyColors.RED),
    CHERRY("Cherry", new Color(187, 55, 125), new Color(251, 211, 233), KeyColors.RED, KeyColors.PURPLE, KeyColors.PINK),
    CHRISTMAS("Christmas", new Color(255, 64, 64), new Color(255, 255, 255), new Color(64, 255, 64), KeyColors.RED, KeyColors.LIME),
    CORAL("Coral", new Color(244, 168, 150), new Color(52, 133, 151), KeyColors.PINK, KeyColors.ORANGE, KeyColors.DARK_BLUE),
    DIGITAL_HORIZON("Digital Horizon", new Color(95, 195, 228), new Color(229, 93, 135), KeyColors.AQUA, KeyColors.RED, KeyColors.PINK),
    EXPRESS("Express", new Color(173, 83, 137), new Color(60, 16, 83), KeyColors.PURPLE, KeyColors.PINK),
    LIME_WATER("Lime Water", new Color(18, 255, 247), new Color(179, 255, 171), KeyColors.AQUA, KeyColors.LIME),
    LUSH("Lush", new Color(168, 224, 99), new Color(86, 171, 47), KeyColors.LIME, KeyColors.DARK_GREEN),
    HALOGEN("Halogen", new Color(255, 65, 108), new Color(255, 75, 43), KeyColors.RED, KeyColors.ORANGE),
    HYPER("Hyper", new Color(236, 110, 173), new Color(52, 148, 230), KeyColors.PINK, KeyColors.DARK_BLUE, KeyColors.AQUA),
    MAGIC("Magic", new Color(74, 0, 224), new Color(142, 45, 226), KeyColors.DARK_BLUE, KeyColors.PURPLE),
    MAY("May", new Color(238, 79, 238), new Color(253, 219, 245), KeyColors.PINK, KeyColors.PURPLE),
    ORANGE_JUICE("Orange Juice", new Color(252, 74, 26), new Color(247, 183, 51), KeyColors.ORANGE, KeyColors.YELLOW),
    PASTEL("Pastel", new Color(243, 155, 178), new Color(207, 196, 243), KeyColors.PINK),
    PUMPKIN("Pumpkin", new Color(241, 166, 98), new Color(255, 216, 169), new Color(227, 139, 42), KeyColors.ORANGE),
    SATIN("Satin", new Color(215, 60, 67), new Color(140, 23, 39), KeyColors.RED),
    SNOWY_SKY("Snowy Sky", new Color(1, 171, 179), new Color(234, 234, 234), new Color(18, 232, 232), KeyColors.AQUA, KeyColors.GRAY),
    STEEL_FADE("Steel Fade", new Color(66, 134, 244), new Color(55, 59, 68), KeyColors.DARK_BLUE, KeyColors.GRAY),
    SUNDAE("Sundae", new Color(206, 74, 126), new Color(122, 44, 77), KeyColors.PINK, KeyColors.PURPLE, KeyColors.RED),
    SUNKIST("Sunkist", new Color(242, 201, 76), new Color(242, 153, 74), KeyColors.YELLOW, KeyColors.ORANGE),
    WATER("Water", new Color(12, 232, 199), new Color(12, 163, 232), KeyColors.AQUA, KeyColors.DARK_BLUE),
    LEGACY("Legacy", new Color(0x70CEFF), new Color(0x70CEFF), KeyColors.AQUA, KeyColors.DARK_BLUE),
    WINTER("Winter", Color.WHITE, Color.WHITE, KeyColors.GRAY, KeyColors.GRAY),
    PEONY("Peony", new Color(226, 208, 249), new Color(207, 171, 255), KeyColors.PINK, KeyColors.GRAY),
    SHADOW("Shadow", new Color(97, 131, 255), new Color(206, 212, 255), KeyColors.AQUA),
    WOOD("Wood", new Color(79, 109, 81), new Color(170, 139, 87), new Color(240, 235, 206), KeyColors.DARK_GREEN),
    CREIDA("Creida", new Color(0xff4e5270).brighter().brighter(), new Color(0xff4e5270).darker(), KeyColors.GRAY),
    CREIDA_TWO("Creida Two", new Color(0xff9ACAEB), new Color(0xff7FBBE6).darker(), KeyColors.GRAY),
    GOTHIC("Gothic", new Color(31, 30, 30), new Color(196, 190, 190), KeyColors.GRAY),
    SEN("Rue", new Color(234, 118, 176), new Color(31, 30, 30), KeyColors.PINK),
    PURPLE("Purple", new Color(0x524391), new Color(0x524391).brighter());

    private final String themeName;
    private final Color firstColor;
    private final Color secondColor;
    private final Color thirdColor;
    private final ArrayList<KeyColors> keyColors;
    private final boolean triColor;

    Themes(String themeName, Color firstColor, Color secondColor, KeyColors... keyColors) {
        this.themeName = themeName;
        this.firstColor = this.thirdColor = firstColor;
        this.secondColor = secondColor;
        this.keyColors = new ArrayList<>(Arrays.asList(keyColors));
        this.triColor = false;
    }

    Themes(String themeName, Color firstColor, Color secondColor, Color thirdColor, KeyColors... keyColors) {
        this.themeName = themeName;
        this.firstColor = firstColor;
        this.secondColor = secondColor;
        this.thirdColor = thirdColor;
        this.keyColors = new ArrayList<>(Arrays.asList(keyColors));
        this.triColor = true;
    }

    public Color getAccentColor(float x, float y) {
        if (this.triColor) {
            float blendFactor = this.getBlendFactor(x, y);
            if (blendFactor <= 0.5f) return Interpolation.interpolate(getSecondColor(), getFirstColor(), blendFactor * 2f);
            else return Interpolation.interpolate(getThirdColor(), getSecondColor(), (blendFactor - 0.5f) * 2f);
        }
        return Interpolation.interpolate(getFirstColor(), getSecondColor(), getBlendFactor(x, y));
    }

    public Color getMixedColor() {
        return Interpolation.interpolate(getFirstColor(),getSecondColor(),0.5f);
    }

    public Color getAccentColor() {
        return getAccentColor(0f, 0f);
    }
    @Deprecated
    public int getRound() {
        return 4;
    }


    public float getBlendFactor(float x, float y) {
        return (float) Math.sin(System.currentTimeMillis() / 600.0f
                + x * 0.005f
                + y * 0.06f
        ) * 0.5f + 0.5f;
    }

    @Getter
    static final Color backgroundShade = new Color(0, 0, 0, 110);

    @Getter
    @AllArgsConstructor
    public enum KeyColors {
        RED(new Color(255, 50, 50)),
        ORANGE(new Color(255, 128, 50)),
        YELLOW(new Color(255, 255, 50)),
        LIME(new Color(128, 255, 50)),
        DARK_GREEN(new Color(50, 128, 50)),
        AQUA(new Color(50, 200, 255)),
        DARK_BLUE(new Color(50, 100, 200)),
        PURPLE(new Color(128, 50, 255)),
        PINK(new Color(255, 128, 255)),
        GRAY(new Color(100, 100, 110));

        private final Color color;
    }
}

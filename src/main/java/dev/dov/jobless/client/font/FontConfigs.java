package dev.dov.jobless.client.font;

import com.google.gson.JsonObject;
import lombok.Getter;

@Getter
public class FontConfigs {

    private int emSize;
    private float lineHeight;
    private float ascender;
    private float descender;
    private float underlineY;
    private float underlineThickness;

    public FontConfigs() {}

    public static FontConfigs parse(final JsonObject object) {
        final FontConfigs metrics = new FontConfigs();

        metrics.emSize = object.get("emSize").getAsInt();
        metrics.lineHeight = object.get("lineHeight").getAsFloat();
        metrics.ascender = object.get("ascender").getAsFloat();
        metrics.descender = object.get("descender").getAsFloat();
        metrics.underlineY = object.get("underlineY").getAsFloat();
        metrics.underlineThickness = object.get("underlineThickness").getAsFloat();

        return metrics;
    }
}
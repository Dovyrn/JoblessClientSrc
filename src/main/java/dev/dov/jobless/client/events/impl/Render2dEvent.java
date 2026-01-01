package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
@Getter
public class Render2dEvent extends Event {
    private final MatrixStack stack;
    private final float scaledWidth,scaledHeight;
    private final DrawContext context;
    public Render2dEvent(MatrixStack stack, float scaledWidth, float scaledHeight, DrawContext context){
        this.stack = stack;
        this.scaledHeight = scaledHeight;
        this.scaledWidth = scaledWidth;
        this.context=  context;
    }
}

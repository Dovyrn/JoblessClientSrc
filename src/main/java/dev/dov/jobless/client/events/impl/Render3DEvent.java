package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;

@AllArgsConstructor
@Getter
public class Render3DEvent extends Event {
    private final MatrixStack stack;
}

package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.client.render.Frustum;

@Getter
@AllArgsConstructor
public class FrustumEvent extends Event {
    private final Frustum frustum;
}

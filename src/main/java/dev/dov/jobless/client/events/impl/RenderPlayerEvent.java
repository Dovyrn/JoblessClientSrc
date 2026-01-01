package dev.dov.jobless.client.events.impl;


import dev.dov.jobless.client.events.api.Event;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

@Getter
public class RenderPlayerEvent extends Event
{
    private final AbstractClientPlayerEntity entity;
    @Setter
    private float yaw;
    @Setter
    private float pitch;

    @Getter
    private MatrixStack matrixStack;
    public RenderPlayerEvent(AbstractClientPlayerEntity entity, MatrixStack matrixStack)
    {
        this.entity = entity;
        this.matrixStack = matrixStack;
    }

}
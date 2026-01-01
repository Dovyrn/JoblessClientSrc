package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.FrustumEvent;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Shadow
    private Frustum frustum;

    @Inject(method = "setupFrustum",at = @At("HEAD"))
    void setupFrustum(Vec3d pos, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo ci){
        FrustumEvent event = new FrustumEvent(frustum);
        Client.getInstance().getEventBus().pre(event);
    }
}


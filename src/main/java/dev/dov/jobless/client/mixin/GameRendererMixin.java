package dev.dov.jobless.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.Render3DEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z", opcode = Opcodes.GETFIELD, ordinal = 0), method = "renderWorld", cancellable = true)
    void onWorldRender(RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();

        Camera camera = mc.gameRenderer.getCamera();
        MatrixStack stack = new MatrixStack();

        RenderSystem.getModelViewStack().pushMatrix().mul(stack.peek().getPositionMatrix());
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));


        camera = mc.getBlockEntityRenderDispatcher().camera;
        if (camera != null) {
            stack.push();
            Vec3d vec3d = camera.getPos();
            stack.translate(-vec3d.x, -vec3d.y, -vec3d.z);
        }
        Render3DEvent event = new Render3DEvent(stack);
        Client.getInstance().getEventBus().pre(event);

        if (event.isCancelled()) {
            ci.cancel();
        }
        RenderSystem.getModelViewStack().popMatrix();
    }

}

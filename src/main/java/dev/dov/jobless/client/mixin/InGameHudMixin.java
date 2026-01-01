package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.Render2dEvent;
import dev.dov.jobless.client.events.impl.RenderCrosshairEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Shadow
    @Final
    private MinecraftClient client;


    @Inject(method = "render", at = @At(value = "HEAD"))
    private void render(DrawContext drawContext, RenderTickCounter rtc, CallbackInfo callbackInfo) {
        Render2dEvent event = new Render2dEvent(drawContext.getMatrices(),client.getWindow().getScaledWidth(), drawContext.getScaledWindowHeight(), drawContext);
        Client.getInstance().getEventBus().pre(event);
    }
    @Inject(method = "renderCrosshair",at = @At(value = "HEAD"),cancellable = true)
    private void renderCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci){
        RenderCrosshairEvent event = new RenderCrosshairEvent(context);
        Client.getInstance().getEventBus().pre(event);

        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}

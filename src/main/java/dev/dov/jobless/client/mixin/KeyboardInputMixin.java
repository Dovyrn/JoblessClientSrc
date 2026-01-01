package dev.dov.jobless.client.mixin;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.api.Event;
import dev.dov.jobless.client.events.impl.MovementInputEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin  {

    @Inject(method = "tick",at = @At("HEAD"),cancellable = true)
    public void tick(CallbackInfo info){
        if (MinecraftClient.getInstance().currentScreen != null) return;
        MovementInputEvent event = new MovementInputEvent();
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            info.cancel();
        }
    }

    @Inject(method = "tick",at = @At("TAIL"))
    public void tickPost(CallbackInfo ci) {
        MovementInputEvent event = new MovementInputEvent();
        Client.getInstance().getEventBus().post(event);
    }
}

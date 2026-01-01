package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.TickEvent;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MinecraftClient.class})
public class MinecraftMixin {

    @Inject(method={"tick"}, at={@At(value="HEAD")}, cancellable=true)
    void tick(CallbackInfo callbackInfo) {
        if (MinecraftClient.getInstance().world == null || MinecraftClient.getInstance().player == null) {
            return;
        }
        TickEvent event = new TickEvent();
        Client.getInstance().getEventBus().pre(event);

        if (event.isCancelled()){
            callbackInfo.cancel();
        }
    }
}

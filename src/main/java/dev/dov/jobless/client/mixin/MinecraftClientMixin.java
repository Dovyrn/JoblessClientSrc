package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.McLoadEvent;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin
{

    @Inject(method="<init>",at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        Client.getInstance().getEventBus().pre(new McLoadEvent());
    }

}

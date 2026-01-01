package dev.dov.jobless.client.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Shadow
    public abstract void sendChatMessage(String content);

    @Unique
    private boolean ignoreSendChatMsg = false;
    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String content, CallbackInfo ci) {
        if (ignoreSendChatMsg) return;
        if (content.startsWith(".")) return;

        ignoreSendChatMsg = true;
        sendChatMessage(content);
        ignoreSendChatMsg = false;
        ci.cancel();
    }
}

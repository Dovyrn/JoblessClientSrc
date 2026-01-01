package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.SendMessageEvent;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.security.auth.callback.Callback;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    public void sendMessage(String chatText, boolean addToHistory, CallbackInfo info) {
        SendMessageEvent event = new SendMessageEvent(chatText);
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            info.cancel();
        }
    }
}

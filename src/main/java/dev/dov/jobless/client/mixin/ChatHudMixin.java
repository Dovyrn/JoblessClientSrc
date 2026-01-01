package dev.dov.jobless.client.mixin;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.RecieveMessageEvent;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.session.report.log.ReceivedMessage;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class ChatHudMixin {

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V",at=@At("HEAD"),cancellable = true)
    public void addMessage(Text message, CallbackInfo ci){
        RecieveMessageEvent event = new RecieveMessageEvent(message.getString());
        Client.getInstance().getEventBus().pre(event);

        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}

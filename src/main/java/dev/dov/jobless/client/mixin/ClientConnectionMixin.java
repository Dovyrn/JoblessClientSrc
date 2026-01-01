package dev.dov.jobless.client.mixin;


import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.PacketRecieveEvent;
import dev.dov.jobless.client.events.impl.PacketSendEvent;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.dov.jobless.client.util.Globals.mc;

@Mixin(value={ClientConnection.class})
public class ClientConnectionMixin {

    @Inject(at={@At(value="HEAD")}, method={"handlePacket"}, cancellable=true)
    private static void handlePacket(Packet<?> packet, PacketListener packetListener, CallbackInfo callbackInfo) {
        PacketRecieveEvent event  = new PacketRecieveEvent(packet);
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }
    }

    @Inject(at={@At(value="HEAD")}, method={"send(Lnet/minecraft/network/packet/Packet;)V"}, cancellable=true)
    void onPacketSend(Packet<?> packet, CallbackInfo callbackInfo) {

        PacketSendEvent event = new PacketSendEvent(packet);
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }
    }
}


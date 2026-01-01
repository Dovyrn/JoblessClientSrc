package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.Getter;
import net.minecraft.network.packet.Packet;

public class PacketSendEvent extends Event {

    @Getter
    private final Packet<?> packet;

    public PacketSendEvent(Packet<?> packet){
        this.packet = packet;
    }
}

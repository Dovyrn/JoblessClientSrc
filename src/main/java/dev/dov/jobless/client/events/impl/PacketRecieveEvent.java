package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.Getter;
import net.minecraft.network.packet.Packet;

public class PacketRecieveEvent extends Event {

    @Getter
    private final Packet<?> packet;

    public PacketRecieveEvent(Packet<?> packet){
        this.packet = packet;
    }
}

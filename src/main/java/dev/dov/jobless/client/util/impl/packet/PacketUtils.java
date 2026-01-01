package dev.dov.jobless.client.util.impl.packet;

import dev.dov.jobless.client.util.Globals;
import lombok.experimental.UtilityClass;
import net.minecraft.network.packet.Packet;

@UtilityClass
public class PacketUtils implements Globals {

    public void sendPacket(Packet<?> packet) {
        mc.getNetworkHandler().sendPacket(packet);
    }
}

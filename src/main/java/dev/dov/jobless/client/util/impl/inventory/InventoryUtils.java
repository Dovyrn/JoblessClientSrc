package dev.dov.jobless.client.util.impl.inventory;

import com.jcraft.jogg.Packet;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.packet.PacketUtils;
import dev.dov.jobless.client.util.impl.world.WorldUtils;
import lombok.experimental.UtilityClass;
import net.minecraft.block.Block;
import net.minecraft.item.*;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;

import java.util.function.Predicate;

@UtilityClass
public class InventoryUtils implements Globals {

    public boolean isWeapon(ItemStack stack) {
        Item a = stack.getItem();
        return a instanceof SwordItem || a instanceof AxeItem || a instanceof MaceItem;
    }
    public int findItem(Item item,boolean inventory) {
        int end = inventory ? 36 : 9;

        for (int i = 0 ; i < end;i++) {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
                return i;
            }
        }
        return -1;
    }

    public int findItem(Predicate<ItemStack> predicate,boolean inventory) {
        int end = inventory ? 36 : 9;

        for (int i = 0 ; i < end;i++) {
            if (predicate.test(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }
        return -1;
    }



}

package dev.dov.jobless.client.modules.impl.combat;

import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.AttackEvent;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.api.settings.impl.BooleanSetting;
import dev.dov.jobless.client.modules.api.settings.impl.IntSetting;
import dev.dov.jobless.client.util.impl.entity.PlayerUtils;
import dev.dov.jobless.client.util.impl.inventory.InventoryUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;

import java.net.Inet4Address;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public class MaceSwap extends BaseModule {

    private final BooleanSetting swapBack = new BooleanSetting(this,"Swap Back",true);
    private final IntSetting delay = new IntSetting(this,"Delay",0,20,3).depends(s->swapBack.getValue()).setDescription("How long to wait to swap back");
    private final BooleanSetting prioAxe = new BooleanSetting(this,"Prioritize axe",true).setDescription("Uses the axe if the target is using a shield");
    private final IntSetting chance  = new IntSetting(this,"Chance",0,100,50);



    public MaceSwap() {
        super("Item Swap","Swaps items upon hit", Category.COMBAT);
    }

    boolean queued = false;

    @EventListener
    public void event(AttackEvent event) {
        if (event.getTarget() instanceof PlayerEntity entity) {
            Predicate<ItemStack> item = s-> (prioAxe.getValue() && !PlayerUtils.isShieldFacingAway(entity)) ? s.getItem() instanceof AxeItem : s.getItem() instanceof MaceItem;
            int slot = InventoryUtils.findItem(item,false);
            int prev = mc.player.getInventory().selectedSlot;
            if (slot != -1 && ThreadLocalRandom.current().nextInt(0,100) <= chance.getValue()) {
                mc.player.getInventory().setSelectedSlot(slot);
                if (swapBack.getValue() && !queued) {
                    queued = true;
                    qm.queue(() -> {
                        mc.player.getInventory().setSelectedSlot(prev);
                        queued = false;
                    }, delay.getValue()+1);
                }
            }
        }
    }
}

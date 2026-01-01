package dev.dov.jobless.client.mixin;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.SwapSlotEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public class PlayerInventoryMixin {

    @Shadow
    @Final
    public PlayerEntity player;

    @Shadow
    public int selectedSlot;

    @Inject(method = "setSelectedSlot",at = @At("HEAD"),cancellable = true)
    void setSelectedSlot(int slot, CallbackInfo ci) {
        if (this.player == MinecraftClient.getInstance().player) {
            SwapSlotEvent event = new SwapSlotEvent(this.selectedSlot,slot);
            Client.getInstance().getEventBus().pre(event);
            if (event.isCancelled()) {
                ci.cancel();
            }
        }
    }

}

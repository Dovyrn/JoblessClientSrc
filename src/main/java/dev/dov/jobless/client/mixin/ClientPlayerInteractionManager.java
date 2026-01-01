package dev.dov.jobless.client.mixin;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.AttackEvent;
import dev.dov.jobless.client.gui.components.settings.impl.MinMaxSettingComponent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.phase.Phase;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.network.ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManager {


    @Inject(method="attackEntity", at={@At(value="HEAD")},cancellable = true)
    void attackEntityPre(PlayerEntity player, Entity target, CallbackInfo callbackInfo) {
        if (player != MinecraftClient.getInstance().player) return;
        AttackEvent event = new AttackEvent(target);
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }
    }


    @Inject(method="attackEntity", at={@At(value="TAIL")},cancellable = true)
    void attackEntityPost(PlayerEntity player, Entity target, CallbackInfo callbackInfo) {
        if (player != MinecraftClient.getInstance().player) return;
        AttackEvent event = new AttackEvent(target);
        Client.getInstance().getEventBus().post(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }

    }
}

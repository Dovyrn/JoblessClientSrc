package dev.dov.jobless.client.util.impl.entity;

import dev.dov.jobless.client.util.Globals;
import lombok.experimental.UtilityClass;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@UtilityClass
public class PlayerUtils implements Globals {

    public boolean isUsingShield(PlayerEntity playerEntity) {
        return (playerEntity.getMainHandStack().getItem() == Items.SHIELD || playerEntity.getOffHandStack().getItem() == Items.SHIELD) && playerEntity.isUsingItem();
    }

    public boolean isShieldFacingAway(PlayerEntity player) {
        if (!isUsingShield(player)) return true;
        Vec3d a = mc.player.getEyePos().subtract(player.getPos()).normalize();

        Vec3d b = new Vec3d(
                -Math.sin(Math.toRadians(player.getYaw())) * Math.cos(Math.toRadians(player.getPitch())),
                -Math.sin(Math.toRadians(player.getPitch())),
                Math.cos(Math.toRadians(player.getYaw())) * Math.cos(Math.toRadians(player.getPitch()))
        ).normalize();

        return b.dotProduct(a) < 0;
    }


}

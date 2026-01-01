package dev.dov.jobless.client.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(LivingEntity.class)
public interface ILivingEntityMixin {

    @Invoker(value = "getEffectiveGravity")
    double invokeGetEffectiveGravity();


    @Invoker(value = "getMovementSpeed")
    float invokeGetMovementSpeed(float slipperiness);

}

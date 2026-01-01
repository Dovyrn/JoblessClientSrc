package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.JumpEvent;
import dev.dov.jobless.client.util.impl.rotation.Rotation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;


@Mixin(value={Entity.class})
public abstract class EntityMixin {

    @Shadow public abstract Vec3d getRotationVector(float pitch, float yaw);

    @ModifyArgs(at=@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;movementInputToVelocity(Lnet/minecraft/util/math/Vec3d;FF)Lnet/minecraft/util/math/Vec3d;"), method={"updateVelocity"})
    void movementInputToVelocity(Args args) {

        JumpEvent event = new JumpEvent(args.get(2));
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            args.set(2, (Object) event.getYaw());
        }
    }

    @Inject(method = "getRotationVec",at=@At("HEAD"),cancellable = true)
    void getRotationVector(float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        Rotation rot = Client.getInstance().getRotationManager().serverRotation;
        if ((Object) this == MinecraftClient.getInstance().player && rot != null) {
            cir.setReturnValue(this.getRotationVector(rot.getPitch(), rot.getYaw()));
        }
    }

}
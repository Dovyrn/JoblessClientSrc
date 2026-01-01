package dev.dov.jobless.client.mixin;

import com.mojang.authlib.GameProfile;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.KbEvent;
import dev.dov.jobless.client.events.impl.MoveEvent;
import dev.dov.jobless.client.events.impl.MovementInputEvent;
import dev.dov.jobless.client.events.impl.RotationEvent;
import dev.dov.jobless.client.modules.api.BaseModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value={ClientPlayerEntity.class})
public abstract class ClientPlayerEntityMixin
        extends AbstractClientPlayerEntity {
    @Unique
    public float y;
    @Unique
    public float p;


    @Inject(method = "tickMovement",at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/Input;tick()V",shift = At.Shift.AFTER))
    public void tickMovement(CallbackInfo ci){
        if (BaseModule.fullNullCheck()) return;

//        MovementInputEvent event = new MovementInputEvent();
//        Client.getInstance().getEventBus().pre(event);
    }


    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"), cancellable = true)
    public void onMoveHook(MovementType movementType, Vec3d movement, CallbackInfo ci) {
        if(BaseModule.fullNullCheck()) return;
        MoveEvent event = new MoveEvent(movement.x, movement.y, movement.z);
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            super.move(movementType, new Vec3d(event.getX(), event.getY(), event.getZ()));
            ci.cancel();
        }
    }


    @Inject(at={@At(value="HEAD")}, method={"sendMovementPackets"})
    void sendMovementPacketsPre(CallbackInfo callbackInfo) {
        y = getYaw();
        p = getPitch();
        RotationEvent event = new RotationEvent(y,p);
        Client.getInstance().getEventBus().pre(event);
        if (event.isCancelled()) {
            setYaw(event.getYaw());
            setPitch(event.getPitch());
        }
    }

    @Inject(at={@At(value="RETURN")}, method={"sendMovementPackets"})
    void sendMovementPacketsPost(CallbackInfo callbackInfo) {
        RotationEvent event = new RotationEvent(y,p);
        Client.getInstance().getEventBus().post(event);
        if (event.isCancelled()) {
            setYaw(y);
            setPitch(p);
        }
    }

    @Shadow
    public abstract float getPitch(float var1);

    public ClientPlayerEntityMixin(ClientWorld clientWorld, GameProfile gameProfile) {
        super(clientWorld, gameProfile);
    }

    public void setVelocityClient(double x, double y, double z) {
        KbEvent event = new KbEvent(x, y, z);
        Client.getInstance().getEventBus().pre(event);
        super.setVelocityClient(event.getX(), event.getY(), event.getZ());
    }



    @Shadow
    public abstract float getYaw(float var1);
}
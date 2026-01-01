package dev.dov.jobless.client.modules.impl.misc;

import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.MovementInputEvent;
import dev.dov.jobless.client.events.impl.TickEvent;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.util.impl.rotation.Rotation;
import dev.dov.jobless.client.util.impl.rotation.RotationUtil;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import io.netty.util.internal.ThreadLocalRandom;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

public class Wander extends BaseModule {

    private static final double radiusSq = 47;
    private static final int interval = 50;

    public Wander() {
        super("Wander", "Advertise and wander", Category.MISC);
    }

    private Rotation goal;
    private final Animation animation = new Animation(Easing.EASE_IN_CIRC, 1000);
    private boolean returningToCenter = false;

    @EventListener
    public void event(TickEvent event) {
        assert mc.player != null;

        if (mc.player.age % 200 == 0) {
            float rand = ThreadLocalRandom.current().nextFloat();
            int smth = ((int) Interpolation.interpolate(1, 6, rand));
            String command = String.format("spawn %,d", smth);
            mc.player.networkHandler.sendChatCommand(command);
        }
        mc.options.pauseOnLostFocus = false;
        double distanceSquared = mc.player.getX() * mc.player.getX() +
                mc.player.getZ() * mc.player.getZ();

        if (distanceSquared >= radiusSq) {
            if (!returningToCenter) {
                Rotation rotationToOrigin = RotationUtil.getRotationsTo(
                        new Vec3d(0, mc.player.getY(), 0)
                );
                setGoal(rotationToOrigin.getYaw());
                returningToCenter = true;
            }
        } else {
            returningToCenter = false;

            if (mc.player.age % interval == 0 && animation.isFinished()) {
                float rand = ThreadLocalRandom.current().nextFloat();
                float yaw = Interpolation.interpolate(-180, 180, rand);
                setGoal(yaw);
            }
        }

        if (!animation.isFinished() && this.goal != null) {
            Rotation interpolated = Interpolation.interpolate(getClientRot(), goal, animation.getDelta());
            mc.player.setYaw(interpolated.getYaw());
        }
    }

    private void setGoal(float yaw) {
        this.goal = new Rotation(yaw, 0f);
        animation.start(0, 1);
    }

    @EventListener
    public void event(MovementInputEvent event) {
        mc.player.setSprinting(true);
        mc.player.input.movementForward = 1;
        mc.player.input.jump();
        event.cancel();
    }

}
package dev.dov.jobless.client.managers;

import dev.dov.jobless.client.util.Globals;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TargetManager implements Globals {


    public enum TargetSort{
        FOV,
        DISTANCE,
        HEALTH
    }
    public PlayerEntity getTarget(TargetSort sort,  float range, boolean head) {
        List<Entity> list = new ArrayList<>();
        if (mc.world == null || mc.player == null) {
            return null;
        }
        mc.world.getEntities().forEach(list::add);
        return list.stream()
                .filter(e -> e instanceof PlayerEntity)
                .sorted(Comparator.comparingDouble(e->{
                    float yaw = mc.player.getYaw();
                    float pitch = mc.player.getPitch();
                    switch (sort) {
                        case FOV -> {
                            double diffX = e.getX() - mc.player.getX();
                            double diffY = e.getY() - mc.player.getY();
                            double diffZ = e.getZ() - mc.player.getZ();
                            double angleYaw = Math.toDegrees(Math.atan2(diffZ, diffX)) - 90;
                            double anglePitch = -Math.toDegrees(Math.atan2(diffY, Math.sqrt(diffX * diffX + diffZ * diffZ)));
                            return Math.abs(yaw - angleYaw) + Math.abs(pitch - anglePitch);
                        }
                        case DISTANCE -> {
                            return mc.player.distanceTo(e);
                        }
                        case HEALTH -> {
                            return ((PlayerEntity) e).getHealth();
                        }
                    }
                    return 0d;
                }))
                .filter(e -> !e.equals(mc.player))
                .filter(e-> mc.player.getEyePos().distanceTo(head?e.getEyePos():e.getPos()) <= range)
                .map(e -> (PlayerEntity) e)
                .findFirst()
                .orElse(null);
    }
}

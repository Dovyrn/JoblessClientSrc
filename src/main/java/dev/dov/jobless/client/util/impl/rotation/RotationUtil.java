package dev.dov.jobless.client.util.impl.rotation;

import dev.dov.jobless.client.util.Globals;
import net.minecraft.util.math.Vec3d;

public class RotationUtil implements Globals {
    public static Rotation getRotationsTo(Vec3d vec) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d diff = vec.subtract(eyePos);

        double diffX = diff.x;
        double diffY = diff.y;
        double diffZ = diff.z;

        double distanceXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, distanceXZ));

        return Rotation.of(yaw,pitch).wrap();
    }

}

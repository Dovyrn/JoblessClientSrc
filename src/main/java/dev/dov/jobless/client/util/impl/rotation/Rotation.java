package dev.dov.jobless.client.util.impl.rotation;

import dev.dov.jobless.client.util.impl.math.MathUtil;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.util.math.Vec3d;

@Setter
@Getter
public class Rotation {
    public Float yaw;
    public Float pitch;

    public Rotation(Float yaw, Float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Vec3d toVector() {
        double yawRad = Math.toRadians(-yaw);
        double pitchRad = Math.toRadians(-pitch);

        double x = Math.cos(pitchRad) * Math.sin(yawRad);
        double y = Math.sin(pitchRad);
        double z = Math.cos(pitchRad) * Math.cos(yawRad);

        return new Vec3d(x, y, z).normalize();
    }


    public Rotation getDif(Rotation other) {
        return new Rotation(Math.abs(this.getYaw() - other.getYaw()),Math.abs(this.getPitch() - other.getPitch()));
    }


    public Rotation mul(Float a){
        return Rotation.of(this.yaw*a,this.pitch*a);
    }
    public Rotation mul(Float yaw, Float pitch){ return Rotation.of(this.yaw*yaw,this.pitch*pitch);

    }
    public Rotation add(Float yaw, Float pitch){
        return Rotation.of(this.yaw+yaw,this.pitch+pitch);
    }
    public Rotation add(Rotation rotation){return this.add(rotation.getYaw(),rotation.getPitch());}


    public Rotation sub(Float yaw, Float pitch){
        return Rotation.of(this.yaw - yaw, this.pitch - pitch);
    }
    public Rotation sub(Rotation rotation){return this.sub(rotation.getYaw(),rotation.getPitch());}


    public static Rotation of(Float yaw, Float pitch){
        return new Rotation(yaw,pitch);
    }

    public Rotation wrap(){
        this.yaw = MathUtil.wrap(this.yaw,-180,180);
        this.pitch = Math.max(-90, Math.min(90, this.pitch));
        return this;
    }
}
package dev.dov.jobless.client.util.impl.smoothing;

import dev.dov.jobless.client.util.impl.rotation.Rotation;
import lombok.experimental.UtilityClass;

import java.awt.*;

@UtilityClass
public class Interpolation {


    public float interpolate(float from, float to, float delta){
        return from + (to-from)*delta;
    }
    public double interpolate(double from, double to, float delta){
        return from + (to-from)*delta;
    }

    public Rotation interpolate(Rotation from, Rotation to, float delta) {
        float yaw = from.getYaw() + angleDiff(from.getYaw(), to.getYaw()) * delta;
        float pitch = from.getPitch() + angleDiff(from.getPitch(), to.getPitch()) * delta;
        return new Rotation(yaw, pitch);
    }


    private  float angleDiff(float from, float to) {
        float diff = ((to - from) % 360.0F + 360.0F) % 360.0F;
        return diff > 180.0F ? diff - 360.0F : diff;
    }

    public Color interpolate(Color from,Color to, float delta){
        int r = (int) (from.getRed() + (to.getRed() - from.getRed())*delta);
        int g = (int) (from.getGreen() + (to.getGreen() - from.getGreen())*delta);
        int b = (int) (from.getBlue() + (to.getBlue() - from.getBlue())*delta);
        int a = (int) (from.getAlpha() + (to.getAlpha() - from.getAlpha())*delta);

        return new Color(r,g,b,a);
    }

}

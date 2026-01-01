package dev.dov.jobless.client.util.impl.math;

public class MathUtil {

    public static float wrap(float value, float min, float max) {
        float range = max - min;
        if (range == 0) return min;
        value = (value - min) % range;
        if (value < 0) value += range;
        return value + min;
    }
}
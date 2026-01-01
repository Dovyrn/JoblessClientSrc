package dev.dov.jobless.client.util.impl.gui;

import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import lombok.Getter;

public class HoverAnimation<T> extends Animation {
    @Getter
    private T hoveredClass;
    private T lastHovered;
    private final float normal, hover;

    private final Animation animation;

    public HoverAnimation(Easing easing, int duration, float normal, float hover) {
        super(easing, duration);
        this.hover = hover;
        this.normal = normal;
        this.animation = new Animation(easing, duration);
    }

    public void update(boolean inside, T clazz) {
        if (inside && hoveredClass != clazz) {
            if (lastHovered == clazz) {
                lastHovered = null;
            }
            hoveredClass = clazz;
            start(normal, hover);
        } else if (hoveredClass == clazz && !inside) {
            lastHovered = hoveredClass;
            hoveredClass = null;
            animation.start(hover, normal);
        }
    }
    public float getDelta(T clazz) {
        if (hoveredClass == clazz) {
            return getDelta();
        } else if (lastHovered == clazz) {
            return animation.getDelta();
        } else {
            return normal;
        }
    }
}

package dev.dov.jobless.client.util.impl.gui;

import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;

public class ToggleAnimation extends Animation {
    public ToggleAnimation(Easing easing, float duration) {
        super(easing, duration);
    }

    boolean state = false;
    public void start(boolean state) {
        if (this.state != state) {
            start(state,true);
            this.state = state;
        }
    }



}

package dev.dov.jobless.client.util.impl.smoothing;

import lombok.Getter;
import lombok.Setter;



public class Animation {

    @Setter
    private Easing easing;
    @Setter
    private float duration;
    private long startTime;

    @Setter
    private boolean reverse = false;

    @Getter
    private float from,to;
    public Animation(final Easing easing, final float duration) {
        this.easing = easing;
        this.startTime = System.currentTimeMillis();
        this.duration = duration;
    }

    public Animation(final Easing easing, final float duration,boolean reverse) {
        this.easing = easing;
        this.startTime = System.currentTimeMillis();
        this.duration = duration;
        this.reverse = reverse;
    }

    public boolean isFinished() {
        return (System.currentTimeMillis() - startTime) >= duration;
    }


    public Animation start(float from, float to){
        this.from = from;
        this.to = to;
        this.startTime = System.currentTimeMillis();
        return this;
    }
    public Animation start(boolean val,boolean smooth){
        this.from = smooth?this.to:(val?0:1);
        this.to = val?1:0;
        this.startTime = System.currentTimeMillis();
        return this;
    }


    public float getDelta() {
        long cur = System.currentTimeMillis();
        float elapsed = cur - startTime;
        float progress = elapsed / duration;

        if (reverse) {
            progress = progress % 2.0f;
            if (progress > 1.0f) {
                progress = 2.0f - progress;
            }
        } else {
            progress = Math.min(progress, 1.0f);
        }

        float eased = easing.getFunction().apply(progress);
        return Interpolation.interpolate(from, to, eased);
    }



}

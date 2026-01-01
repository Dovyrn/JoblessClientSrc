package dev.dov.jobless.client.util.impl.gui;


import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import dev.dov.jobless.client.util.impl.time.Timer;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;


import java.awt.*;

@Getter
@Setter
public class ScrollBar implements Globals {

    private float target, scroll, max = 25;
    private Timer stopwatch = new Timer();
    private Timer stopWatch2 = new Timer();
    private boolean scrollingIsAllowed, active, animating;

    private float wheelDelta;


    public void addWheelDelta(float delta) {
        this.wheelDelta += delta*6;
    }



    public void onRender() {
        if (stopWatch2.delay(50)) {
            final float wheel = wheelDelta;
            wheelDelta = 0;

            float stretch = 30;
            active = wheel != 0;
            target = Math.min(Math.max(target + wheel / 2, max - (wheel == 0 ? 0 : stretch)), (wheel == 0 ? 0 : stretch));

            stopWatch2.reset();
        }

        for (int i = 0; i < stopwatch.getElapsedTime(); ++i) {
            scroll = Interpolation.interpolate(scroll, target, 1E-2F);
        }

        animating = Math.abs(scroll - target) > 0.5;
        stopwatch.reset();
    }

    public void renderScrollBar(MatrixStack stack,float x,float y, float visibleHeight) {
        float percentage = (getScroll()) / getMax();
        float scrollBarHeight = Math.abs(visibleHeight - ((getMax() / (getMax() - visibleHeight)) * visibleHeight));

        scrollingIsAllowed = scrollBarHeight < visibleHeight;
        if (!scrollingIsAllowed) return;

        float scrollY = y + visibleHeight * percentage - scrollBarHeight * percentage;
        Color color = ColorUtils.withAlpha(Color.WHITE, 60);

        Render2DEngine.roundedRectangle(stack,x, scrollY, 1, scrollBarHeight, 0.5f, color);
    }

}

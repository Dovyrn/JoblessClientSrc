package dev.dov.jobless.client.gui.components.settings.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.settings.api.BaseSettingsComponent;
import dev.dov.jobless.client.modules.api.settings.impl.BooleanSetting;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import dev.dov.jobless.client.util.impl.gui.ToggleAnimation;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

public class BooleanSettingComponent extends BaseSettingsComponent<BooleanSetting> {
    private float x,y,width,height;
    public BooleanSettingComponent(Object parent, BooleanSetting setting) {
        super(parent, setting);
        animation.start(getSetting().getValue(),true);
    }

    private final ToggleAnimation animation = new ToggleAnimation(Easing.LINEAR,100);
    @Override
    public boolean onClicked(float mouseX, float mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
            if (GuiUtils.isInside(x,y,width,height,mouseX,mouseY)){
                getSetting().setValue(!getSetting().getValue());
            }
        }
        return true;
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {

    }

    @Override
    public void render(MatrixStack stack, float x, float y, float mouseX, float mouseY) {

        animation.start(this.getSetting().getValue());

        this.width = 16;
        this.height = 8;
        this.x = renderName(stack,x,y);
        this.y = y + (font.getProRounded().getLineHeight() - height) / 2.0f;
        float xo = Interpolation.interpolate(0,width-8,animation.getDelta());
        Color color = Interpolation.interpolate(getBackground(),Client.getInstance().getTheme().getMixedColor(),animation.getDelta());
        Render2DEngine.roundedRectangle(stack,this.x,this.y,width,height,4,color);
        Render2DEngine.roundedRectangle(stack,this.x+xo,this.y,8,8,4,Color.WHITE);
    }


}

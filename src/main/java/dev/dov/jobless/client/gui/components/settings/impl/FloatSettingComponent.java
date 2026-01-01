package dev.dov.jobless.client.gui.components.settings.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.modules.ModuleComponent;
import dev.dov.jobless.client.gui.components.settings.api.BaseSettingsComponent;
import dev.dov.jobless.client.modules.api.settings.impl.FloatSetting;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import dev.dov.jobless.client.util.impl.math.MathUtil;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import lombok.Getter;
import lombok.val;
import net.minecraft.client.util.math.MatrixStack;

public class FloatSettingComponent extends BaseSettingsComponent<FloatSetting> {
    private float x, y, height;
    private final float width = 100f;
    private boolean isDragging = false;
    private float sliderPercentage;

    public FloatSettingComponent(Object parent, FloatSetting setting) {
        super(parent, setting);
        this.sliderPercentage = (setting.getValue() - setting.getMin()) / (setting.getMax() - setting.getMin());
    }

    @Override
    public boolean onClicked(float mouseX, float mouseY, int button) {
        if (GuiUtils.isInside(x - 1, y, width + 2, height + 4, mouseX, mouseY) && button == 0) {
            isDragging = true;
            updateValue(mouseX);
        }
        return true;
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {
        if (button == 0) isDragging = false;
    }

    @Override
    public void render(MatrixStack stack, float x, float y, float mouseX, float mouseY) {
        renderName(stack, x, y);
        this.x = x + (ModuleComponent.getWidth() - 90 - width);
        this.height = 6;
        float height = 3;
        this.y = y + (font.getProRounded().getLineHeight() - height) / 2.0f;
        if (isDragging) updateValue(mouseX);


        float fillWidth = width * sliderPercentage;

        Render2DEngine.roundedRectangle(stack, this.x, this.y, width, height, 1.5f, getBackground());

        RenderUtil.scissor(this.x, this.y, fillWidth, height);
        Render2DEngine.drawRoundedGradientRect(stack, this.x, this.y, width, height, height / 2f, Client.getInstance().getTheme().getFirstColor(), ColorUtils.withAlpha(Client.getInstance().getTheme().getMixedColor(), 25), false);
        RenderSystem.disableScissor();

        float circleSize = 7;
        float handleX = this.x + fillWidth - circleSize / 2;
        float handleY = this.y + (height - circleSize) / 2;

        boolean inside = isDragging || GuiUtils.isInside(handleX,handleY,circleSize,circleSize,mouseX,mouseY);

        Render2DEngine.dropShadow(stack,12,handleX,handleY,circleSize,circleSize,50,circleSize/2f);
        Render2DEngine.roundedRectangle(stack, handleX, handleY, circleSize, circleSize, circleSize / 2, Client.getInstance().getTheme().getFirstColor());
        String text = String.valueOf(this.getSetting().getValue());
        hoverAnim.update(inside,this);
        float textWidth = font.getProRounded().getWidth(text, 8f);
        font.getProRounded().render(stack, text, handleX + (circleSize - textWidth) / 2, handleY - 1.5f - font.getProRounded().getLineHeight(), 8f, ColorUtils.withAlpha(Colors.TEXT.get(),(int)(Colors.TEXT.get().getAlpha()*hoverAnim.getDelta(this))).getRGB());
    }

    private void updateValue(float mouseX) {
        float clamped = Math.clamp(mouseX - this.x, 0, width);
        sliderPercentage = clamped / width;

        float min = getSetting().getMin();
        float max = getSetting().getMax();
        float inc = getSetting().getIncrement();

        float rawValue = min + sliderPercentage * (max - min);

        float roundedValue = Math.round(rawValue / inc) * inc;
        roundedValue = Math.clamp(roundedValue, min, max);

        getSetting().setValue(roundedValue);
    }


}

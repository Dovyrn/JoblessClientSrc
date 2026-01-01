package dev.dov.jobless.client.gui.components.settings.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.modules.ModuleComponent;
import dev.dov.jobless.client.gui.components.settings.api.BaseSettingsComponent;
import dev.dov.jobless.client.modules.api.settings.impl.MinMaxSetting;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import dev.dov.jobless.client.util.impl.useful.Pair;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

public class MinMaxSettingComponent extends BaseSettingsComponent<MinMaxSetting> {
    private float x, y, height;
    private final float width = 100f;

    private Pair<Boolean, Float> first;
    private Pair<Boolean, Float> second;

    public MinMaxSettingComponent(Object parent, MinMaxSetting setting) {
        super(parent, setting);
        first = new Pair<>(false, (setting.getFirst() - setting.getMin()) / (setting.getMax() - setting.getMin()));
        second = new Pair<>(false, (setting.getSecond() - setting.getMin()) / (setting.getMax() - setting.getMin()));
    }

    @Override
    public boolean onClicked(float mouseX, float mouseY, int button) {
        if (GuiUtils.isInside(x - 1, y, width + 2, height + 4, mouseX, mouseY) && button == 0) {
            float disA = Math.abs(x + (width * first.getSecond()) - mouseX);
            float disB = Math.abs(x + (width * second.getSecond()) - mouseX);
            first.setFirst(disA <= disB);
            second.setFirst(disA > disB);
            updateValue(mouseX);
        }
        return true;
    }

    private void updateValue(float mouseX) {
        float clamped = Math.clamp(mouseX - this.x, 0, width);
        float newPercentage = clamped / width;

        float min = getSetting().getMin();
        float max = getSetting().getMax();
        float inc = getSetting().getIncrement();

        if (first.getFirst()) {
            if (newPercentage > second.getSecond()) {
                first.setFirst(false);
                second.setFirst(true);
                first.setSecond(second.getSecond());
            } else {
                if (newPercentage - second.getSecond() < 0.1f) return;
                first.setSecond(newPercentage);
            }
        }

        if (second.getFirst()) {
            if (newPercentage < first.getSecond()) {
                second.setFirst(false);
                first.setFirst(true);
                second.setSecond(first.getSecond());
            } else {
                if (newPercentage - first.getSecond() < 0.1f) return;
                second.setSecond(newPercentage);
            }
        }

        float rawFirst = min + first.getSecond() * (max - min);
        float roundedFirst = Math.round(rawFirst / inc) * inc;
        roundedFirst = Math.clamp(roundedFirst, min, max);
        getSetting().setFirst(roundedFirst);

        float rawSecond = min + second.getSecond() * (max - min);
        float roundedSecond = Math.round(rawSecond / inc) * inc;
        roundedSecond = Math.clamp(roundedSecond, min, max);
        getSetting().setSecond(roundedSecond);
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {
        if (button == 0) {
            first.setFirst(false);
            second.setFirst(false);
        }
    }

    @Override
    public void render(MatrixStack stack, float x, float y, float mouseX, float mouseY) {
        renderName(stack, x, y);
        this.x = x + (ModuleComponent.getWidth() - 90 - width);

        this.height = 3;
        this.y = y + (font.getProRounded().getLineHeight() - height) / 2.0f;

        if (first.getFirst() || second.getFirst()) updateValue(mouseX);

        float firstPos = width * first.getSecond();
        float secondPos = width * second.getSecond();

        Render2DEngine.roundedRectangle(stack, this.x, this.y, width, height, 2, getBackground());
        float circleSize = 7;

        float knobX1 = this.x + firstPos - circleSize / 2;
        float knobY = this.y + (height - circleSize) / 2;
        float knobX2 = this.x + secondPos - circleSize / 2;
        Color a = ColorUtils.withAlpha(Client.getInstance().getTheme().getMixedColor(), 25);
        RenderUtil.scissor(knobX1+3.5f,this.y,knobX2-knobX1+3.5f,height);
        Render2DEngine.horizontalGradient(stack, this.x, this.y, width,height,  Client.getInstance().getTheme().getFirstColor(), a);
        RenderSystem.disableScissor();

        boolean inside = first.getFirst() || second.getFirst() || GuiUtils.isInside(knobX1, knobY, circleSize, circleSize, mouseX, mouseY) || GuiUtils.isInside(knobX2,knobY,circleSize,circleSize,mouseX,mouseY);
        hoverAnim.update(inside, this);
        Render2DEngine.dropShadow(stack, 12, knobX1, knobY, circleSize, circleSize, 50, circleSize / 2f);
        Render2DEngine.roundedRectangle(stack, knobX1, knobY, circleSize, circleSize, circleSize / 2, Client.getInstance().getTheme().getFirstColor());

        Render2DEngine.dropShadow(stack, 12, knobX2, knobY, circleSize, circleSize, 50, circleSize / 2f);
        Render2DEngine.roundedRectangle(stack, knobX2, knobY, circleSize, circleSize, circleSize / 2, Client.getInstance().getTheme().getFirstColor());

        String firstText = String.valueOf((int) getSetting().getFirst());
        String secondText = String.valueOf((int) getSetting().getSecond());

        float firstTextWidth = font.getProRounded().getWidth(firstText, 8f);
        float secondTextWidth = font.getProRounded().getWidth(secondText, 8f);

        int textAlpha = (int)(Colors.TEXT.get().getAlpha() * hoverAnim.getDelta(this));
        font.getProRounded().render(stack, firstText, knobX1 + (circleSize - firstTextWidth) / 2, knobY - 1.5f - font.getProRounded().getLineHeight(), 8f, ColorUtils.withAlpha(Colors.TEXT.get(), textAlpha).getRGB());
        font.getProRounded().render(stack, secondText, knobX2 + (circleSize - secondTextWidth) / 2, knobY - 1.5f - font.getProRounded().getLineHeight(), 8f, ColorUtils.withAlpha(Colors.TEXT.get(), textAlpha).getRGB());
    }


}
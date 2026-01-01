package dev.dov.jobless.client.gui.components.settings.impl;

import dev.dov.jobless.client.gui.components.settings.api.BaseSettingsComponent;
import dev.dov.jobless.client.modules.api.settings.impl.MultipleSetting;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;

public class MultipleSettingComponent extends BaseSettingsComponent<MultipleSetting<?>> {
    private float x,y,height;
    public MultipleSettingComponent(Object parent, MultipleSetting<?> setting) {
        super(parent, setting);
    }

    @Override
    public boolean onClicked(float mouseX, float mouseY, int button) {
        return true;
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {

    }

    @Override
    public void render(MatrixStack stack, float x, float y, float mouseX, float mouseY) {

    }


}

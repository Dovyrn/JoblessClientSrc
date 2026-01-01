package dev.dov.jobless.client.gui.components.settings.impl;

import dev.dov.jobless.client.gui.components.settings.api.BaseSettingsComponent;
import dev.dov.jobless.client.modules.api.settings.impl.ModeSetting;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.boss.BossBar;

import java.awt.*;

public class ModeSettingComponent extends BaseSettingsComponent<ModeSetting<?>> {
    private float x,y,height;
    private float width = 74;
    private boolean expanded;

    public ModeSettingComponent(Object parent, ModeSetting<?> setting) {
        super(parent, setting);
    }

    @Override
    public boolean onClicked(float mouseX, float mouseY, int button) {
        if (button !=0) return false;
        if (GuiUtils.isInside(x+59,y,58,height,mouseX,mouseY)){
            this.getSetting().cycle();
        } else if (GuiUtils.isInside(x+59,y,15,height,mouseX,mouseY)){
            this.expanded = !this.expanded;
        } else if (this.expanded) {
            // Select from dropdown; idfk
        }
        return true;
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {

    }

    @Override
    public void render(MatrixStack stack, float x, float y, float mouseX, float mouseY) {
        renderName(stack,x,y);
        this.height = 10;
        this.x = x;
        this.y = y;
        font.getProRounded().render(stack,beautify(this.getSetting().getMode().toString()),x+59,y,Color.WHITE.getRGB());
    }



    private String beautify(String str) {
        if (str == null || str.isEmpty()) return "";
        char[] a = str.trim().toLowerCase().toCharArray();

        for (int i = 0; i < a.length; i++) {
            if (a[i] == '-' || a[i] == '_'){
                a[i] = ' ';
            }
        }
        a[0] = Character.toUpperCase(a[0]);
        return String.valueOf(a);
    }

}

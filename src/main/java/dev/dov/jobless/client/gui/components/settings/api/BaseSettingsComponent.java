package dev.dov.jobless.client.gui.components.settings.api;

import dev.dov.jobless.client.gui.components.settings.impl.IntSettingComponent;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;

import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.HoverAnimation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

public abstract class BaseSettingsComponent<T extends BaseSetting<?,?>> implements Globals{

    protected static final HoverAnimation<BaseSettingsComponent<?>> hoverAnim = new HoverAnimation<>(Easing.EASE_OUT_EXPO,300,0,1);


    @Getter
    private final Object parent;

    @Getter
    private final Color background = new Color(255,255,255,30);
    @Getter
    private final T setting;

    public BaseSettingsComponent(Object parent,T setting){
        this.parent = parent;
        this.setting = setting;
    }

    public abstract boolean onClicked(float mouseX, float mouseY, int button);

    public abstract void onReleased(float mouseX, float mouseY, int button);

    public abstract void render(MatrixStack stack, float x, float y, float mouseX, float mouseY);


    public float getHeight(){
        return 10;
    }

    protected float renderName(MatrixStack stack,float x, float y) {
        font.getProRounded().render(stack,this.getSetting().getName(),x,y, 9.25f,Colors.SECONDARY_TEXT.getRGB());
        return font.getProRounded().getWidth(this.getSetting().getName(),9.25f)+3+x;
    }
}

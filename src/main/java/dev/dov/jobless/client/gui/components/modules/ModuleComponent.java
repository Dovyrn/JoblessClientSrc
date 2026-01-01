package dev.dov.jobless.client.gui.components.modules;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.settings.api.BaseSettingsComponent;
import dev.dov.jobless.client.gui.components.settings.impl.*;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.impl.*;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.Debugging;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import dev.dov.jobless.client.util.impl.gui.HoverAnimation;
import dev.dov.jobless.client.util.impl.gui.ToggleAnimation;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class ModuleComponent implements  Globals , Debugging {

    @Getter
    private final BaseModule module;
    @Getter
    private final List<BaseSettingsComponent<?>> settingsComponents;
    Animation expandAnimation;

    @Getter
    private float x,y,height;

    @Getter
    private static final float width = 283;


    private static final HoverAnimation<ModuleComponent> hoverAnimation =
            new HoverAnimation<>(Easing.EASE_OUT_EXPO, 150, 20f, 35f);

    private final ToggleAnimation toggleAnim = new ToggleAnimation(Easing.EASE_OUT_EXPO, 300);
    boolean expanded = false;


    public ModuleComponent(BaseModule module) {
        this.module = module;

        this.settingsComponents = module.getSettings().stream()
                .filter(s -> {
                    String name = s.getName();
                    return !name.equals("hudModuleX") && !name.equals("hudModuleY");
                })
                .map(setting -> (BaseSettingsComponent<?>) switch (setting) {
                    case BooleanSetting s      -> new BooleanSettingComponent(module, s);
                    case FloatSetting s        -> new FloatSettingComponent(module, s);
                    case IntSetting s          -> new IntSettingComponent(module, s);
                    case MinMaxSetting s       -> new MinMaxSettingComponent(module, s);
                    case ModeSetting<?> s      -> new ModeSettingComponent(module, s);
                    case MultipleSetting<?> s  -> new MultipleSettingComponent(module, s);
                    default -> throw new IllegalStateException("Unexpected value: " + setting);
                })
                .collect(Collectors.toUnmodifiableList());
        this.expandAnimation =
                new Animation(Easing.EASE_OUT_EXPO, 100 + settingsComponents.size() * 25);
        this.expandAnimation.start(0,0);
        toggleAnim.start(module.isEnabled(),true);
    }


    public void onClicked(float mouseX, float mouseY, int button) {
        if (GuiUtils.isInside(x,y,width,38,mouseX,mouseY)){
            if (button == GLFW.GLFW_MOUSE_BUTTON_2){
                this.expanded = !expanded;
                expandAnimation.start(expanded,true);
            } else if (button == GLFW.GLFW_MOUSE_BUTTON_1){
                this.module.toggle();
            }
        }


        if (this.expanded){
            for (BaseSettingsComponent<?> a : settingsComponents) {
                if (!a.onClicked(mouseX,mouseY,button)){
                    break;
                }
            }
        }
    }

    public void onReleased(float mouseX, float mouseY, int button) {
        if (this.expanded) {
            settingsComponents.forEach(baseSettingsComponent -> baseSettingsComponent.onReleased(mouseX, mouseY, button));
        }
    }

    public void render(MatrixStack stack, float x, float y,float mouseX, float mouseY) {
        float baseHeight = 38;
        float expandedHeight = baseHeight;
        toggleAnim.start(module.isEnabled());
        for (BaseSettingsComponent<?> s: settingsComponents) {
            if (s.getSetting().visible()) {
                expandedHeight += s.getHeight() + 9;
            }
        }
        expandedHeight+=4;
        
        this.height = baseHeight + (expandedHeight - baseHeight) * expandAnimation.getDelta();
        boolean inside = GuiUtils.isInside(x, y, width, height, mouseX, mouseY) && !module.isEnabled();
        hoverAnimation.update(inside, this);
        float alpha = hoverAnimation.getDelta(this);

        this.x = x;
        this.y = y;
        Render2DEngine.roundedRectangle(stack,x,y,width,height,6, Colors.OVERLAY.get());

        final Color fontColor = Colors.TEXT.getWithAlpha(200);
        Render2DEngine.roundedRectangle(stack,x,y,width,height,6,ColorUtils.withAlpha(Color.BLACK,(int)alpha));

        toggleAnim.setDuration(150);

        float fontSize = 10.5f;
        float xOffset=3f*toggleAnim.getDelta();

        Color a = Interpolation.interpolate(fontColor,gui.gradientFirst(), toggleAnim.getDelta());
        Color b = Interpolation.interpolate(fontColor,gui.gradientSecond(), toggleAnim.getDelta());

        Render2DEngine.roundedRectangle(stack,x,y,xOffset,height,xOffset,0,xOffset,0, Interpolation.interpolate(Client.getInstance().getTheme().getFirstColor(),Client.getInstance().getTheme().getSecondColor(),0.2f));
        Render2DEngine.horizontalGradient(stack,x+xOffset,
                y,75,height,
                ColorUtils.withAlpha(Client.getInstance().getTheme().getMixedColor(),15),
                new Color(0,0,0,0));

        toggleAnim.setDuration(300);
        xOffset = 3;
        font.getProRounded().renderHorizontalGradient(stack,module.getName(),x+6+xOffset,y+7,fontSize,a,b);


        font.getProRounded().render(stack,module.getDescription(),x+6+xOffset,y+23, fontSize*0.75f,ColorUtils.withAlpha(fontColor,70).getRGB());

        RenderSystem.setShaderColor(1f,1f,1f,Math.min(expandAnimation.getDelta()+0.5f,1));
        //        debug(Client.getInstance().getTheme());
//        new ChunkBuilder(mc.world,mc.worldRenderer,mc.
//        )
//        Render2DEngine.drawSeparator(stack,x,y+baseHeight,this.width,1f,new Color(231, 229, 235, 40));
        if (expandAnimation.getDelta() > 0.01f){

            float yo = 38;
            float settingsHeight = height - 38;
            RenderUtil.scissor(x,y+yo,width,this.height-baseHeight);
            if (settingsHeight > 0) {
                for (BaseSettingsComponent<?> s: settingsComponents) {
                    if (s.getSetting().visible()) {
                            s.render(stack,x+16,y+yo+2 + 1,mouseX,mouseY);

                        yo+=s.getHeight() + 9;
                    }
                }
            }
            RenderSystem.disableScissor();
        }
        RenderSystem.setShaderColor(1f,1f,1f,1f);

    }

}


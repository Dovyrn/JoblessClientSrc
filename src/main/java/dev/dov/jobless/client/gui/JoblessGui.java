package dev.dov.jobless.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.SidebarComponent;
import dev.dov.jobless.client.modules.impl.visual.ClickGui;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.awt.*;


public class JoblessGui extends Screen implements Globals {


    private final Animation scaleAnimation = new Animation(Easing.EASE_IN_EXPO, 300);
    private final Animation alphaAnimation = new Animation(Easing.EASE_IN_EXPO, 300);
    private final Animation gradientAnimation = new Animation(Easing.LINEAR, 2000, true).start(0, 1);

    @Getter
    private float x = -1, y = -1;
    private boolean isClosing;

    private ClickGui clickGuiModule;

    @Getter
    private final SidebarComponent sidebar = new SidebarComponent();

    public JoblessGui() {
        super(Text.empty());
    }

    @Override
    public void init() {
        if (x < 0 || y < 0) {
            x = (mc.getWindow().getScaledWidth() - getWidth()) / 2f;
            y = (mc.getWindow().getScaledHeight() - getHeight()) / 2f;
        }

        clickGuiModule = Client.getInstance().getModuleManager().getModule(ClickGui.class);
        isClosing = false;

        scaleAnimation.setEasing(Easing.EASE_OUT_EXPO);
        scaleAnimation.setDuration(300);
        scaleAnimation.start(0, 1);

        alphaAnimation.setEasing(Easing.EASE_OUT_EXPO);
        alphaAnimation.setDuration(300);
        alphaAnimation.start(0, 1f);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (isClosing && alphaAnimation.getDelta() == 0 && alphaAnimation.getTo() == 0) {
            mouseReleased(mouseX,mouseY,0);
            clickGuiModule.toggle();
            return;
        }



        MatrixStack stack = context.getMatrices();
        float scaleDelta = scaleAnimation.getDelta();
        float alphaDelta = alphaAnimation.getDelta();

        stack.push();
        float translateX = (x + getWidth() / 2f) * (1 - scaleDelta);
        float translateY = (y + getHeight() / 2f) * (1 - scaleDelta);
        stack.translate(translateX, translateY, 0);
        stack.scale(scaleDelta, scaleDelta, 0);


        RenderSystem.setShaderColor(1, 1, 1, alphaDelta);

        Render2DEngine.dropShadow(stack, 20, x, y, getWidth(), getHeight(), 40, 12.0f);

        Color glassBackground = ColorUtils.withAlpha(Colors.BACKGROUND.get(), (int) (245 * alphaDelta));
        Render2DEngine.roundedRectangle(stack, x, y, getWidth(), getHeight(), 7, glassBackground);
        
        float sidebarWidthBase = sidebar.getWidth();

        Render2DEngine.horizontalGradient(stack, x + sidebarWidthBase, y, 100, getHeight(),
                ColorUtils.withAlpha(gradientSecond(), 12), new Color(0, 0, 0, 0));

        sidebar.render(stack, mouseX, mouseY, x, y, getWidth(), getHeight(), alphaDelta);
        
        RenderSystem.setShaderColor(1, 1, 1, 1);
        stack.pop();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        sidebar.onKey(keyCode,modifiers);
        if (keyCode == 256 && !isClosing) {
            if (sidebar.getSearchComponent().isFocused()) {
                sidebar.getSearchComponent().setFocused(false);
                return true;
            }

            isClosing = true;
            scaleAnimation.setEasing(Easing.LINEAR);
            scaleAnimation.start(1, 0);
            alphaAnimation.setEasing(Easing.LINEAR);
            alphaAnimation.setDuration(100);
            alphaAnimation.start(0.95f, 0);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }




    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        float delta = (float) verticalAmount;
        sidebar.onScrolled((float)mouseX,(float)mouseY,delta);
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float mx = (float) mouseX, my = (float) mouseY;
        sidebar.onClicked(mx, my, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        float mx = (float) mouseX, my = (float) mouseY;
        sidebar.onReleased(mx, my, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }


    public float getWidth(){
        return 500.0f;
    }
    public float getHeight(){
        return 320.0f;
    }

    public Color gradientFirst() {
        Color first = Client.getInstance().getTheme().getFirstColor();
        Color second = Client.getInstance().getTheme().getSecondColor();
        return Interpolation.interpolate(first, second, gradientAnimation.getDelta());
    }

    public Color gradientSecond() {
        Color first = Client.getInstance().getTheme().getFirstColor();
        Color second = Client.getInstance().getTheme().getSecondColor();
        return Interpolation.interpolate(second, first, gradientAnimation.getDelta());
    }

    public Color gradientMix() {
        return Interpolation.interpolate(gradientFirst(),gradientSecond(),0.5f);
    }


}

package dev.dov.jobless.client.gui.components.tab;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.modules.ModuleComponent;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.Debugging;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import dev.dov.jobless.client.util.impl.gui.ScrollBar;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;
import java.util.List;

public class CategoryComponent extends TabComponent implements Debugging {

    @Getter
    private float x, y, width, height;

    @Getter
    private final Animation animation = new Animation(Easing.LINEAR, 200);
    @Getter
    private final Category category;
    @Getter
    private final List<ModuleComponent> moduleComponents;
    private final ScrollBar scrollBar = new ScrollBar();

    public CategoryComponent(Category cat) {
        this.category = cat;
        moduleComponents = Client.getInstance().getModuleManager()
                .getModulesByCat(cat)
                .stream()
                .map(ModuleComponent::new)
                .toList();
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float offset, float sidebarWidth) {
        float textSize = 8.75f;
        float iconSize = 10.0f;

        this.x = gui.getX() + 10;
        this.y = gui.getY() + offset + 8;
        this.width = sidebarWidth - 20;
        this.height = 18;
        boolean selected = gui.getSidebar().getSelectedTab() == this;

        float mul = gui.getSidebar().getHoverAlpha(this);

        int textColor = selected ? Colors.TEXT.getRGB() : Colors.SECONDARY_TEXT.getRGB();

        RenderSystem.setShaderColor(1, 1, 1, mul);
        float iconX = getX() + 10.0f + animation.getDelta() * 0.015f;
        float iconY = getY() + (getHeight() - iconSize) / 2.0f;
        font.getIcons().render(stack, category.getIcon(), iconX, iconY, iconSize, textColor);

        float textX = iconX + iconSize + 10.0f;
        float textY = getY() + (getHeight() - font.getPro().getLineHeight(textSize)) / 2.0f;
        font.getPro().render(stack, category.toString(), textX, textY, textSize, textColor);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        if (selected) {
            float height = renderModules(stack, mouseX, mouseY, scrollBar, moduleComponents);
            float scrollX = gui.getX() + gui.getWidth() - 4;
            float scrollY = gui.getY() + 7.0f;
            scrollBar.onRender();
            scrollBar.renderScrollBar(stack, scrollX, scrollY, gui.getHeight() - 14.0f);
            scrollBar.setMax(-height + gui.getHeight() - 7.0f);
        }
    }

    public static float renderModules(MatrixStack stack, float mouseX, float mouseY, ScrollBar scrollBar,
            List<ModuleComponent> moduleComponents) {
        float moduleY = gui.getY() + 7.0f + scrollBar.getScroll();
        float moduleX = 140.0f + gui.getX();
        float height = 0;

        float scissorY = gui.getY() + 7.0f;
        float scissorWidth = gui.getWidth() - 140.0f - 4.0f;
        float scissorHeight = gui.getHeight() - 14.0f;

        RenderUtil.scissor(moduleX, scissorY, scissorWidth, scissorHeight);

        for (ModuleComponent module : moduleComponents) {
            module.render(stack, moduleX, moduleY, mouseX, mouseY);

            float modH = module.getHeight() + 7.0f;
            moduleY += modH;
            height += modH;
        }

        RenderSystem.disableScissor();
        return height;
    }

    @Override
    public void onScrolled(float mouseX, float mouseY, float delta) {
        float x = gui.getX() + gui.getSidebar().getSidebarWidthBase();
        float w = gui.getWidth() - gui.getSidebar().getSidebarWidthBase();
        if (GuiUtils.isInside(x, gui.getY(), w, gui.getHeight(), mouseX, mouseY)) {
            scrollBar.addWheelDelta(delta);
        }
    }

    @Override
    public void onClicked(float mouseX, float mouseY, int button) {
        float categoryHeight = 18.0f;
        boolean inside = GuiUtils.isInside(getX(), getY(), getWidth(), categoryHeight, mouseX, mouseY);
        var selected = gui.getSidebar().getSelectedTab();

        if (inside && selected != this) {
            animation.start(0, 255);
            gui.getSidebar().setTab(this);
        }

        if (gui.getSidebar().getSelectedTab() == this)
            moduleComponents.forEach(m -> m.onClicked(mouseX, mouseY, button));
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {
        if (gui.getSidebar().getSelectedTab() == this)
            moduleComponents.forEach(m -> m.onReleased(mouseX, mouseY, button));
    }

    @Override
    public void renderSelection(MatrixStack stack, float selectionY, float alpha) {
        float categoryHeight = 18.0f;
        Color first = gui.gradientFirst();
        Color second = gui.gradientSecond();
        Render2DEngine.drawRoundedGradientRect(stack, getX(), selectionY, getWidth(), categoryHeight, 6.0f,
                ColorUtils.withAlpha(first, (int) alpha),
                ColorUtils.withAlpha(second, (int) alpha), false);
    }


}

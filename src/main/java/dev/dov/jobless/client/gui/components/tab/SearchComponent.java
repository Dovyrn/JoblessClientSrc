package dev.dov.jobless.client.gui.components.tab;

import dev.dov.jobless.client.gui.components.modules.ModuleComponent;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import dev.dov.jobless.client.util.impl.gui.ScrollBar;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import dev.dov.jobless.client.util.impl.string.input.InputHandler;
import dev.dov.jobless.client.util.impl.string.search.SearchAlgorithm;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

public class SearchComponent extends TabComponent {

    private final InputHandler inputHandler = new InputHandler(false);
    private final ScrollBar scrollBar = new ScrollBar();
    private final Animation cursor = new Animation(Easing.EASE_OUT_EXPO,530,true).start(-200,200);

    @Getter
    private float x,y,width,height;

    @Getter
    @Setter
    private boolean focused;

    private final List<ModuleComponent> results = new ArrayList<>();
    private final List<ModuleComponent> total = new ArrayList<>();

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float offset, float sidebarWidth) {
        this.x = gui.getX() + 11.0f;
        this.y = gui.getY() + 59.5f;
        this.width = gui.getSidebar().getSidebarWidthBase() - 24.0f;
        this.height = 18.0f;

        float rad = height/3f;

        Color bg = Color.WHITE;
        Render2DEngine.roundedRectangle(stack,x,y,width,height,rad, ColorUtils.withAlpha(bg,20));

        float iconSize = 10.5f;
        float iconX = x + 8.0f;
        float iconY = y + (height - iconSize) / 2.0f;
        font.getIcons().render(stack, Category.getSearchIcon(), iconX, iconY, iconSize, Colors.TRINARY_TEXT.get().brighter().getRGB());

        float textX = iconX + iconSize + 6.0f;
        float textY = y + (height - font.getPro().getLineHeight(8.5f)) / 2.0f;
        String text = "Search...";
        if (isFocused()){
            cursor.setEasing(Easing.EASE_OUT_QUINT);
            text = inputHandler.getText();
            float cursorX = textX + font.getPro().getWidth(text.substring(0,inputHandler.getCursor()), 8.5f);
            Render2DEngine.roundedRectangle(stack, cursorX, textY, 1, font.getPro().getLineHeight(8.5f), 0, ColorUtils.withAlpha(Colors.TEXT.get(),(int)cursor.getDelta()));
        }
        if (gui.getSidebar().getSelectedTab() == this) {
            float height = CategoryComponent.renderModules(stack, mouseX, mouseY,scrollBar,results);
            float scrollX = gui.getX() + gui.getWidth() - 4;
            float scrollY = gui.getY() + 7.0f;
            scrollBar.onRender();
            scrollBar.renderScrollBar(stack, scrollX, scrollY, gui.getHeight() - 14.0f);
            scrollBar.setMax(-height + gui.getHeight() - 7.0f);
        }
        font.getPro().render(stack, text, textX, textY, 8.5f, Colors.TRINARY_TEXT.getRGB());

    }


    @Override
    public void onClicked(float mouseX,float mouseY,int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
            focused = GuiUtils.isInside(getX(), getY(), getWidth(), getHeight(), mouseX, mouseY);
            if (focused) {
                gui.getSidebar().setTab(this);
                if (total.isEmpty()) {
                    gui.getSidebar().getCategoryComponents().forEach(e -> total.addAll(e.getModuleComponents()));
                    if (inputHandler.getText().isEmpty()) {
                        results.addAll(total);
                    }
                }
            }
        }
        if (gui.getSidebar().getSelectedTab() == this){
            results.forEach(e->e.onClicked(mouseX,mouseY,button));

        }
    }

    @Override
    public void onScrolled(float mouseX,float mouseY,float delta) {
        if (gui.getSidebar().getSelectedTab() !=this ) return;
        if (!focused) return;
        float x = gui.getX() + gui.getSidebar().getSidebarWidthBase();
        float w = gui.getWidth() - gui.getSidebar().getSidebarWidthBase();
        if (GuiUtils.isInside(x,gui.getY(),w,gui.getHeight(),mouseX,mouseY)) {
            scrollBar.addWheelDelta(delta);
        }
    }

    public void onKey(int key, int modifiers) {
        if (!focused) return;
        if (gui.getSidebar().getSelectedTab() !=this ) return;

        if (key == GLFW.GLFW_KEY_ENTER) {
            focused = false;
            return;
        }
        results.clear();
        inputHandler.update(key,modifiers);

        if (inputHandler.getText().trim().isEmpty()) {
            results.addAll(total);
            return;
        }

        List<BaseModule> searched = SearchAlgorithm.search(
                moduleManager,
                inputHandler.getText().trim(),
                BaseModule.class);

        if (searched.isEmpty()) return;


        Set<BaseModule> matched = new HashSet<>(searched);
        for (ModuleComponent a: total) {
            if (matched.contains(a.getModule())) {
                results.add(a);
            }
        }
    }

    @Override
    public void onReleased(float mouseX, float mouseY, int button) {
    }
    
    @Override
    public boolean shouldHover(float mouseX, float mouseY) {
        return false;
    }
    
    @Override
    public void renderSelection(MatrixStack stack, float selectionY, float alpha) {
    }


}

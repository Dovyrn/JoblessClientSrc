package dev.dov.jobless.client.gui.components;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.gui.components.tab.CategoryComponent;
import dev.dov.jobless.client.gui.components.tab.SearchComponent;
import dev.dov.jobless.client.gui.components.tab.TabComponent;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.color.Colors;
import dev.dov.jobless.client.util.impl.gui.HoverAnimation;
import dev.dov.jobless.client.util.impl.smoothing.Animation;
import dev.dov.jobless.client.util.impl.smoothing.Easing;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SidebarComponent implements Globals {

    @Getter
    private final List<TabComponent> tabComponents = new ArrayList<>();
    @Getter @Setter
    private TabComponent selectedTab;

    @Getter
    private final float sidebarWidthBase = 130.0f;
    @Getter
    private final SearchComponent searchComponent = new SearchComponent();

    private final Animation slideAnimation = new Animation(Easing.EASE_OUT_CUBIC, 200);
    private final HoverAnimation<TabComponent> hoverAnimation =
            new HoverAnimation<>(Easing.EASE_OUT_QUAD, 150, 1f, 0.65f);

    private float globalSlideY = 0f;
    private boolean isSliding = false;

    private static final float NORMAL_ALPHA = 120f;
    private static final float SLIDE_ALPHA = 30f;

    public SidebarComponent() {
        for (Category category : Category.values()) {
            tabComponents.add(new CategoryComponent(category));
        }
        tabComponents.add(searchComponent);
        selectedTab = tabComponents.getFirst();
    }

    public void     render(MatrixStack stack, int mouseX, int mouseY, float x, float y, float width, float height, float alphaDelta) {
        Color accentColor = Client.getInstance().getTheme().getAccentColor();
        Color sidebarColor = ColorUtils.withAlpha(Colors.SECONDARY.get(), (int) (250 * alphaDelta));
        Color sidebarBorder = ColorUtils.withAlpha(Colors.SECONDARY.get().brighter(), (int) (180 * alphaDelta));
        Color glassOverlay = ColorUtils.withAlpha(accentColor, (int) (6 * alphaDelta));

        Render2DEngine.roundedRectangle(stack, x, y, sidebarWidthBase, height, 7, sidebarColor);
        Render2DEngine.roundedRectangle(stack, x, y, sidebarWidthBase, height, 7, glassOverlay);

        Color topHighlight = ColorUtils.withAlpha(accentColor, (int) (10 * alphaDelta));
        Color bottomHighlight = ColorUtils.withAlpha(accentColor, (int) (4 * alphaDelta));
        Render2DEngine.verticalGradient(stack, x, y, sidebarWidthBase, 80.0f, topHighlight, new Color(0, 0, 0, 0));
        Render2DEngine.verticalGradient(stack, x, y + height - 80.0f, sidebarWidthBase, 80.0f, new Color(0, 0, 0, 0), bottomHighlight);

        Render2DEngine.roundedRectangle(stack, x + sidebarWidthBase - 0.5f, y + 5, 0.5f, height - 10.0f, 0, sidebarBorder);

        float offsetX = 5;
        float offsetY = 5;

        Render2DEngine.roundedImage(stack, Identifier.of("jobless", "textures/sylphie.png"),
                x + 10 + offsetX, y + 10f + offsetY, 24.0f, 24.0f, 12);

        float profileX = x + 39f;
        float nameY = y + 11f;
        float statusY = y + 30 - font.getProRounded().getLineHeight(6.5f);

        font.getProRounded().render(stack, "Dovyrn", profileX + offsetX, nameY + offsetY, Colors.TEXT.getRGB());
        font.getProRounded().render(stack, "UUID 0", profileX + offsetX, statusY + offsetY, 6.5f, Colors.SECONDARY_TEXT.getRGB());


        Render2DEngine.drawSeparator(stack, x, y + 50, sidebarWidthBase + 1, 1f, new Color(231, 229, 235, 40));
        searchComponent.render(stack, mouseX, mouseY, 59.5f, sidebarWidthBase + alphaDelta);

        float sidebarWidth = sidebarWidthBase + alphaDelta;
        float a = 85.0f;

        for (TabComponent tab : tabComponents) {
            if (tab instanceof CategoryComponent) {
                if (getSelectedTab() == tab && isSliding) {
                    if (slideAnimation.getDelta() >= 100) {
                        isSliding = false;
                        globalSlideY = tab.getY();
                    }
                }

                boolean inside = tab.shouldHover(mouseX, mouseY) && getSelectedTab() != tab;
                hoverAnimation.update(inside, tab);


                if (getSelectedTab() == tab) {
                    float currentY = tab.getY();
                    if (isSliding && slideAnimation.getDelta() < 100) {
                        float progress = slideAnimation.getDelta() / 100.0f;
                        currentY = globalSlideY + (progress * (tab.getY() - globalSlideY));
                    }

                    float alpha = getAlpha();

                    tab.renderSelection(stack, currentY, alpha);
                }

                tab.render(stack, mouseX, mouseY, a, sidebarWidth);
                a += 24.0f;
            }
        }
    }


    private float getAlpha() {
        float alpha;
        if (!isSliding || slideAnimation.getDelta() >= 100) {
            alpha = NORMAL_ALPHA;
        } else {
            float progress = slideAnimation.getDelta() / 100.0f;
            float alphaRange = NORMAL_ALPHA - SLIDE_ALPHA;

            if (progress <= 0.2f) {
                alpha = NORMAL_ALPHA - ((progress / 0.2f) * alphaRange);
            } else if (progress >= 0.8f) {
                float fadeBackProgress = (progress - 0.8f) / 0.2f;
                alpha = SLIDE_ALPHA + (fadeBackProgress * alphaRange);
            } else {
                alpha = SLIDE_ALPHA;
            }
        }
        return alpha;
    }

    public void onScrolled(float mouseX, float mouseY,float verticalAmount) {
        tabComponents.forEach(c -> c.onScrolled(mouseX,mouseY,verticalAmount));
    }

    public void onClicked(float mouseX, float mouseY, int button) {
        tabComponents.forEach(c -> c.onClicked(mouseX, mouseY, button));
    }

    public void onReleased(float mouseX, float mouseY, int button) {
        tabComponents.forEach(c -> c.onReleased(mouseX, mouseY, button));
    }

    public void onKey(int key, int modifiers) {
        searchComponent.onKey(key,modifiers);
    }

    public float getWidth() {
        return sidebarWidthBase;
    }

    public List<CategoryComponent> getCategoryComponents() {
        return tabComponents.stream()
                .filter(tab -> tab instanceof CategoryComponent)
                .map(tab -> (CategoryComponent) tab)
                .toList();
    }

    public void setTab(TabComponent tab) {
        TabComponent selected = getSelectedTab();

        if (selected != null && selected != tab) {
            if (selected instanceof CategoryComponent && ((CategoryComponent) selected).getAnimation().getTo() == 255) {
                ((CategoryComponent) selected).getAnimation().start(255, 0);
            }

            globalSlideY = selected.getY();
            isSliding = true;
            slideAnimation.start(0, 100);
        }

        if (tab instanceof CategoryComponent && ((CategoryComponent) tab).getAnimation().getTo() != 255) {
            ((CategoryComponent) tab).getAnimation().start(0, 255);
        }

        setSelectedTab(tab);
    }

    public float getHoverAlpha(TabComponent tab) {
        return hoverAnimation.getDelta(tab);
    }

}
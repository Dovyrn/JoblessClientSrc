package dev.dov.jobless.client.gui.components.tab;

import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.gui.GuiUtils;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;

public abstract class TabComponent implements Globals {

    public abstract void render(MatrixStack stack, float mouseX, float mouseY, float offset, float sidebarWidth);
    

    public abstract void onClicked(float mouseX, float mouseY, int button);
    
    public abstract void onReleased(float mouseX, float mouseY, int button);
    
    public abstract void onScrolled(float mouseX, float mouseY, float delta);
    
    public boolean shouldHover(float mouseX, float mouseY){
        return GuiUtils.isInside(getX(),getY(),getWidth(),getHeight(),mouseX,mouseY);
    }
    
    public abstract void renderSelection(MatrixStack stack, float selectionY, float alpha);

    public abstract float getWidth();
    public abstract float getHeight();
    public abstract float getX();
    public abstract float getY();
}

package dev.dov.jobless.client.util.impl.gui;

public class GuiUtils {


    public static boolean isInside(float x, float y, float width, float height, float mouseX, float mouseY) {
        return mouseX >= x && mouseX <= x + width &&
                mouseY >= y && mouseY <= y + height;
    }
    public static float center(float x, float width){
        return x-width/2;
    }
    public static float center(float x, float fWidth, float sWidth){
        return x+ (fWidth - sWidth)/2;
    }
}

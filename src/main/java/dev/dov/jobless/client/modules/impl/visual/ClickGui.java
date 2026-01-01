package dev.dov.jobless.client.modules.impl.visual;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.api.settings.impl.BooleanSetting;
import lombok.Getter;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends BaseModule {


    @Getter
    BooleanSetting blur = new BooleanSetting(this,"Blur",true).setDescription("Adds a simple blur behind the gui");

    public ClickGui() {
        super("Click Gui","Displays a gui that lets you configure the client", Category.VISUAL, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    double previousScale;

    @Override
    public void onEnable(){
        previousScale = mc.getWindow().getScaleFactor();
        mc.getWindow().setScaleFactor(MinecraftClient.IS_SYSTEM_MAC ? 3:2);
        mc.setScreen(Client.getInstance().getClickGui());
    }
    @Override
    public void onDisable(){
        mc.getWindow().setScaleFactor(previousScale);
        mc.setScreen(null);
    }


}

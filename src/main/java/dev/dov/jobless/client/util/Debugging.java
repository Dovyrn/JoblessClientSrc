package dev.dov.jobless.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public interface Debugging {

    default void debug(Object object){
        if (MinecraftClient.getInstance().inGameHud !=null){
            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.of(object.toString()));
        }else {
            System.out.println(object);
        }
    }
}

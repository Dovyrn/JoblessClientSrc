package dev.dov.jobless.client.mixin;


import dev.dov.jobless.client.Client;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Window.class)
public class WindowMixin {

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/glfw/GLFW;glfwWindowHint(II)V",
                    remap = false
            )
    )
    private void redirectHints(int hint, int value) {
        if (hint == GLFW.GLFW_CONTEXT_VERSION_MAJOR) {
            GLFW.glfwWindowHint(hint, Client.isOpenGL46 ? 4 : 3);
            return;
        }
        if (hint == GLFW.GLFW_CONTEXT_VERSION_MINOR) {
            GLFW.glfwWindowHint(hint, Client.isOpenGL46 ? 6 : 3);
            return;
        }
        GLFW.glfwWindowHint(hint, value);
    }
}


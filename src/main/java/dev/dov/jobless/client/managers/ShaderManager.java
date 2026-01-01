package dev.dov.jobless.client.managers;

import dev.dov.jobless.client.render.shader.api.CoreShader;
import dev.dov.jobless.client.util.Debugging;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;

import java.util.ArrayList;
import java.util.List;

@Getter
@Slf4j
public class ShaderManager implements SimpleSynchronousResourceReloadListener, Debugging {
    @Getter
    private final List<CoreShader> shaders = new ArrayList<>();

    static {
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new ShaderManager());
    }

    @Override
    public Identifier getFabricId() {
        return Identifier.of(Client.MOD_ID, "reload_shaders");
    }

    @Override
    public void reload(ResourceManager manager) {
        load();
    }

    public void load() {
        try {
            shaders.forEach(CoreShader::load);
        } catch (Exception e) {
            log.error("Failed to load shaders", e);
        }
    }
    @SuppressWarnings("unchecked")
    public <T extends CoreShader> T getShader(Class<T> shaderClass){
        return (T) shaders.stream()
                .filter(shaderClass::isInstance)
                .findFirst()
                .orElse(null);
    }
}

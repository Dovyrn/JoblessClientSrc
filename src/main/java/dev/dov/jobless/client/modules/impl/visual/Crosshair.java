package dev.dov.jobless.client.modules.impl.visual;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.RenderCrosshairEvent;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.api.settings.impl.ModeSetting;
import dev.dov.jobless.client.render.engine.Render2DEngine;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import net.minecraft.util.Identifier;

import java.awt.*;

public class Crosshair extends BaseModule {

    private final ModeSetting<CrosshairMode> crosshairModeModeSetting = new ModeSetting<>(this,"Mode",CrosshairMode.SYLPHIE);

    enum CrosshairMode {
        SYLPHIE;
    }

    public Crosshair() {
        super("Crosshair","Custom crosshair", Category.VISUAL);
    }

    @EventListener
    public void event(RenderCrosshairEvent event) {
        event.cancel();
        switch (crosshairModeModeSetting.getMode()) {
            case SYLPHIE -> {

                Identifier identifier = Identifier.of(Client.MOD_ID,"textures/crosshair.png");
                Render2DEngine.image(event.getContext().getMatrices(), RenderUtil.getGlId(identifier), ((float) event.getContext().getScaledWindowWidth() /2)-85, ((float) event.getContext().getScaledWindowHeight() /2)-38,100,100, Color.WHITE);
            }
        }
    }
}

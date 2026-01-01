package dev.dov.jobless.client.mixin;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.modules.api.BaseModule;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.dov.jobless.client.events.impl.KeyEvent;


@Mixin(value={Keyboard.class})
public class    KeyboardMixin {
    @Inject(method = { "onKey" }, at = { @At("HEAD") }, cancellable = true)
    void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (key != -1 && action == 1) {

            KeyEvent keyEvent = new KeyEvent(key,action);
            Client.getInstance().getEventBus().pre(keyEvent);
            if(keyEvent.isCancelled()){
                ci.cancel();
            }
            for (BaseModule module: Client.getInstance().getModuleManager().getModules()) {
                if (module.getKey() == key) {
                    module.toggle();
                }
            }
        }

    }
}
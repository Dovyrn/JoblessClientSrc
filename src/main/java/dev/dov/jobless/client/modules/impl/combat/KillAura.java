package dev.dov.jobless.client.modules.impl.combat;

import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.MovementInputEvent;
import dev.dov.jobless.client.events.impl.TickEvent;
import dev.dov.jobless.client.managers.TargetManager;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.api.settings.impl.*;
import dev.dov.jobless.client.util.impl.entity.PlayerUtils;
import dev.dov.jobless.client.util.impl.rotation.RotationUtil;
import dev.dov.jobless.client.util.impl.useful.Priority;
import net.minecraft.entity.player.PlayerEntity;

public class KillAura extends BaseModule  {


    private final BooleanSetting booleanSetting = new BooleanSetting(this,"Boolean Setting",false);
    private final IntSetting intSetting = new IntSetting(this,"Int Setting",0,10,5);
    private final FloatSetting floatSetting = new FloatSetting(this,"Float Setting",0f,10f,4f);
    private final ModeSetting<Mode> modeSetting = new ModeSetting<>(this,"Mode Setting",Mode.FIRST);
    private final MultipleSetting<Mode> modeMultipleSetting =  new MultipleSetting<>(this,"Multiple Setting",Mode.FIRST,Mode.SECOND);
    private final MinMaxSetting minMaxSetting = new MinMaxSetting(this,"Min Max Setting",0f,10f,4f,6f);
    


    enum Mode{
        FIRST,
        SECOND,
        THIRD
    }

    private PlayerEntity target;

    public KillAura(){
        super("Kill Aura","Rotates for now", Category.COMBAT);
    }

    @EventListener
    public void event(TickEvent event){
        target = targetManager.getTarget(TargetManager.TargetSort.DISTANCE,3,true);
        if (target != null) {
            setRotation(RotationUtil.getRotationsTo(target.getEyePos()), Priority.HIGH);
        }
    }



}

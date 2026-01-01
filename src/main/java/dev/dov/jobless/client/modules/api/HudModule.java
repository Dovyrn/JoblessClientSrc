package dev.dov.jobless.client.modules.api;

import dev.dov.jobless.client.events.impl.Render2dEvent;
import dev.dov.jobless.client.modules.api.settings.impl.FloatSetting;
import lombok.Getter;
import lombok.Setter;

public abstract class HudModule extends BaseModule {


    @Getter
    @Setter
    private float width,height;

    @Getter
    private FloatSetting xSetting = new FloatSetting(this,"hudModuleX",0,1,0);
    @Getter
    private FloatSetting ySetting = new FloatSetting(this,"hudModuleY",0,1,0);


    protected HudModule(String name, String description, Category category,float x, float y) {
        super(name, description, category);
        this.xSetting.setValue(x);
        this.ySetting.setValue(y);
    }

    public abstract void event(Render2dEvent event);
}

package dev.dov.jobless.client.modules.api.settings.impl;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;
import lombok.Getter;

public class FloatSetting extends BaseSetting<Float,FloatSetting> {
    @Getter
    private final float min,max, increment;
    @Getter
    private final int decimalPoints;
    public FloatSetting(BaseModule owner, String name, float min, float max, float value, float increment, int decimalPoints){
        super(owner,name,value);
        this.min = min;
        this.max =max;
        this.increment = increment;
        this.decimalPoints = decimalPoints;
    }
    public FloatSetting(BaseModule owner, String name, float min, float max, float value){
        this(owner,name,min,max,value,1,2);
    }

}
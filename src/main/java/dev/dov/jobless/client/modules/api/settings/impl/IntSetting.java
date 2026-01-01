package dev.dov.jobless.client.modules.api.settings.impl;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;
import lombok.Getter;

public class IntSetting extends BaseSetting<Integer,IntSetting> {
    @Getter
    private final int min,max, increment;
    public IntSetting(BaseModule owner, String name, int min, int max, int value, int increment){
        super(owner,name,value);
        this.min = min;
        this.max =max;
        this.increment = increment;
    }
    public IntSetting(BaseModule owner, String name, int min, int max, int value){
        this(owner,name,min,max,value,1);
    }



}

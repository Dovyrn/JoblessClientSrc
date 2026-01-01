package dev.dov.jobless.client.modules.api.settings.impl;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import dev.dov.jobless.client.util.impl.useful.Pair;
import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.ThreadLocalRandom;


public class MinMaxSetting extends BaseSetting<Pair<Float, Float>,MinMaxSetting> {


    @Getter
    private final float min,max,increment;

    @Getter
    private final int decimalPoints;

    private final Pair<Float, Float> pair;


    public MinMaxSetting(BaseModule owner, String name, float min, float max, float first, float second, float increment, int decimalPoints) {
        super(owner, name, new Pair<>(first,second));
        this.min=min;
        this.max=max;
        this.increment = increment;
        this.decimalPoints = decimalPoints;
        this.pair = new Pair<>(first,second);
    }
    public MinMaxSetting(BaseModule owner, String name, float min, float max, float first, float second) {
        this(owner,name,min,max,first,second,1f,2);
    }

    public void setFirst(float val){
        this.pair.setFirst(val);
    }
    public void setSecond(float val){
        this.pair.setSecond(val);
    }
    public float getFirst(){
        return this.pair.getFirst();
    }

    public float getSecond(){
        return this.pair.getSecond();
    }


    public float getRandomValue() {
        return ThreadLocalRandom.current().nextFloat(getFirst(),getSecond());
    }


}

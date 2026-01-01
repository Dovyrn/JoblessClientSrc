package dev.dov.jobless.client.modules.api.settings.impl;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
public class ModeSetting<T extends Enum<T>> extends BaseSetting<T,ModeSetting<T>> {

    @Getter
    @Setter
    private int index;
    @Getter
    private final List<T> modes;


    public ModeSetting(BaseModule owner, String name, T value) {
        super(owner, name, value);
        this.modes = List.of(value.getDeclaringClass().getEnumConstants());
        this.index = modes.indexOf(value);
    }
    public T getMode() {
        return modes.get(index);
    }

    public void setMode(T mode) {
        index = modes.indexOf(mode);
    }

    public void setModeIndex(int mode) {
        index = mode;
    }

    public int getModeIndex() {
        return index;
    }


    public void cycle() {
        if (index < modes.size() - 1)
            index++;
        else index = 0;
    }

    public boolean isMode(T mode) {
        return index == modes.indexOf(mode);
    }
}

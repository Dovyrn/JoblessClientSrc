package dev.dov.jobless.client.modules.api.settings.impl;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;
import lombok.Getter;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class MultipleSetting<T extends Enum<T>> extends BaseSetting<Set<T>, MultipleSetting<T>> {

    private final List<T> possibleValues;
    private final Class<T> enumClass;
    @SafeVarargs
    public MultipleSetting(BaseModule owner, String name, T... initialSelected) {
        super(owner, name, new HashSet<>(List.of(initialSelected)));
        this.enumClass = initialSelected[0].getDeclaringClass();
        this.possibleValues = List.of(this.enumClass.getEnumConstants());
    }

    public boolean isSelected(T value) {
        return getValue().contains(value);
    }

    public void toggle(T value) {
        Set<T> selected = getValue();
        if (selected.contains(value)) {
            selected.remove(value);
        } else {
            selected.add(value);
        }
    }


}
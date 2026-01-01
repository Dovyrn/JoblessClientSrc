package dev.dov.jobless.client.modules.api.settings;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.util.impl.string.search.Searchable;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;

public abstract class BaseSetting<T, S extends BaseSetting<T, S>> implements Searchable {
    @Setter
    @Getter
    private String name;

    @Getter
    private String description;
    @Getter
    @Setter
    private T value;

    private Predicate<T> visible;

    @Getter
    private final BaseModule owner;

    private  BaseSetting<?,?> parent;

    protected BaseSetting(BaseModule owner, String name, T value) {
        this.name = name;
        this.value = value;
        this.owner = owner;
        this.owner.getSettings().add(this);
    }

    @SuppressWarnings("unchecked")
    public S setDescription(String desc) {
        this.description = desc;
        return (S) this;
    }
    @SuppressWarnings("unchecked")
    public S setParent(BaseSetting<?,?> setting){
        this.parent = setting;
        return (S) this;
    }

    public boolean visible() {
        return visible == null || visible.test(this.value);
    }

    @SuppressWarnings("unchecked")
    public S depends(Predicate<T> visible) {
        this.visible = visible;
        return (S) this;
    }

    @Override
    public List<String> getSearchableFields() {
        return Stream.of(name, description)
                .filter(Objects::nonNull)
                .toList();
    }


    @Override
    public Searchable getParent() {
        return parent != null ? parent : owner;
    }
}
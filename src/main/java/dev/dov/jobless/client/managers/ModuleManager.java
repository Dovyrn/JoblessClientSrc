package dev.dov.jobless.client.managers;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.impl.combat.KillAura;
import dev.dov.jobless.client.modules.impl.combat.MaceSwap;
import dev.dov.jobless.client.modules.impl.misc.Wander;
import dev.dov.jobless.client.modules.impl.movement.MovementModule;
import dev.dov.jobless.client.modules.impl.visual.ClickGui;
import dev.dov.jobless.client.modules.impl.visual.Crosshair;
import dev.dov.jobless.client.modules.impl.visual.Search;
import dev.dov.jobless.client.modules.impl.visual.SpotifyHud;
import dev.dov.jobless.client.util.impl.string.search.Searchable;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager implements Searchable {

    @Getter
    private final List<BaseModule> modules = new ArrayList<>();

    public ModuleManager(){
        addModule(new ClickGui());
        addModule(new KillAura());
        addModule(new MovementModule());
        addModule(new MaceSwap());
        addModule(new SpotifyHud());
        addModule(new Search());
        addModule(new Crosshair());
        addModule(new Wander());
    }

    public void addModule(BaseModule module){
        this.modules.add(module);
    }


    public List<BaseModule> getModulesByCat(Category category) {
        return modules.stream()
                .filter(module -> module.getCategory() == category)
                .toList();
    }

    @SuppressWarnings("unchecked")
    public <T extends BaseModule> T getModule(Class<T> moduleClass) {
        return (T) modules.stream()
                .filter(moduleClass::isInstance)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<String> getSearchableFields() {
        return List.of();
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Searchable> getNestedSearchableFields(){
        return (List<Searchable>)(List<?>) modules;
    }

    @Override
    public Searchable getParent(){
        return null;
    }
}

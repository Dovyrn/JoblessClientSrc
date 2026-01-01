package dev.dov.jobless.client.modules.api;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;
import dev.dov.jobless.client.util.Debugging;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.rotation.Rotation;
import dev.dov.jobless.client.util.impl.string.search.Searchable;
import dev.dov.jobless.client.util.impl.useful.Priority;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseModule implements Globals, Searchable, Debugging {
    @Getter
    private final List<BaseSetting<?,?>> settings = new ArrayList<>();
    @Getter
    @Setter
    private int key;
    @Getter
    @Setter
    private boolean enabled =false;

    @Getter
    private final Category category;

    @Getter
    private final String name,description;

    protected BaseModule(String name, String description, Category category){
        this(name,description,category,-1);
    }

    protected BaseModule(String name, String description,Category category, int key){
        this.name = name;
        this.description = description;
        this.key = key;
        this.category = category;
    }
    public static boolean fullNullCheck(){
        return mc.player == null || mc.world == null;
    }

    protected void onDisable(){}
    protected void onEnable(){}

    protected Rotation getClientRot(){
        return Rotation.of(mc.player.getYaw(),mc.player.getPitch());
    }
    protected Rotation getServerRot(){
        return rotManager.serverRotation;
    }

    public void toggle(){
        this.enabled = !this.enabled;
        if (enabled) enable();
        else disable();
    }


    public final void enable(){
        Client.getInstance().getEventBus().register(this);
        onEnable();
    }
    public final void disable(){
        Client.getInstance().getEventBus().unregister(this);
        onDisable();
    }

    protected void setRotation(Rotation rotation, Priority priority) {
        Client.getInstance().getRotationManager().request(this,rotation,priority);
    }

    protected void setRotation(Rotation rotation) {
        Client.getInstance().getRotationManager().request(this,rotation,Priority.MEDIUM);
    }

    @Override
    public List<String> getSearchableFields() {
        return List.of(name,description);
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Searchable> getNestedSearchableFields() {
        return (List<Searchable>)(List<?>) settings;
    }

}

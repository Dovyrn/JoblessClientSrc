package dev.dov.jobless.client.managers;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.api.EventType;
import dev.dov.jobless.client.events.impl.JumpEvent;
import dev.dov.jobless.client.events.impl.MovementInputEvent;
import dev.dov.jobless.client.events.impl.RotationEvent;
import dev.dov.jobless.client.events.impl.TickEvent;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.entity.PlayerUtils;
import dev.dov.jobless.client.util.impl.rotation.Rotation;
import dev.dov.jobless.client.util.impl.useful.Pair;
import dev.dov.jobless.client.util.impl.useful.Priority;

import java.util.HashMap;
import java.util.Map;

public class RotationManager implements Globals {

    private final Map<Object, Pair<Rotation, Priority>> activeRotations = new HashMap<>();

    public Rotation serverRotation;
    public Rotation prevServerRotation;

    public RotationManager() {
        Client.getInstance().getEventBus().register(this);
    }

    public void request(Object source, Rotation to, Priority priority) {
        if (to == null || priority == null) return;
        activeRotations.put(source, new Pair<>(to, priority));
    }

    @EventListener(priority = Priority.LOWEST)
    public void event(TickEvent event) {
        this.prevServerRotation = this.serverRotation;

        Pair<Rotation, Priority> alpha = null;

        for (Pair<Rotation, Priority> rotation : this.activeRotations.values()) {
            if (alpha == null || rotation.getSecond().getLevel() > alpha.getSecond().getLevel()) {
                alpha = rotation;
            }
        }

        if (alpha != null) {
            this.serverRotation = alpha.getFirst().wrap();
        } else {
            this.serverRotation = null;
        }
        this.activeRotations.clear();
    }

    @EventListener(priority = Priority.LOWEST,type = EventType.ALL)
    public void event(RotationEvent event) {
        if (this.serverRotation != null) {
            mc.player.headYaw = this.serverRotation.getYaw();
            mc.player.bodyYaw = this.serverRotation.getYaw();
            event.setYaw(this.serverRotation.getYaw());
            event.setPitch(this.serverRotation.getPitch());
        }
        event.cancel();
    }


    @EventListener
    public void event(JumpEvent event) {
        if (this.serverRotation != null) {
            if (this.serverRotation.yaw != null) {
                event.setYaw(this.serverRotation.getYaw());
            }
            event.cancel();
        }
    }


}
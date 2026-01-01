package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class RotationEvent extends Event {
    public float yaw;
    public float pitch;

}
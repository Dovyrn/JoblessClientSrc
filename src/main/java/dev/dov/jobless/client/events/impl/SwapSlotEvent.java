package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SwapSlotEvent extends Event {
    private final int prev;
    private final int slot;
}

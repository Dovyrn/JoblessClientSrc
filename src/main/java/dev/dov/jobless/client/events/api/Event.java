package dev.dov.jobless.client.events.api;

import lombok.Getter;

@Getter
public abstract class Event {

    private boolean cancelled;

    public void cancel() {
        this.cancelled = true;
    }

}

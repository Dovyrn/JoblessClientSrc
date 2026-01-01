package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import dev.dov.jobless.client.events.api.EventListener;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SendMessageEvent extends Event {
    String message;
}

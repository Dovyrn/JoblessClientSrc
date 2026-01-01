package dev.dov.jobless.client.events.impl;


import dev.dov.jobless.client.events.api.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class KeyEvent extends Event {
    int key,action;
}

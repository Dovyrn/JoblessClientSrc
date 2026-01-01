package dev.dov.jobless.client.events.api;


import dev.dov.jobless.client.util.impl.useful.Priority;
import oshi.jna.platform.mac.SystemB;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EventListener {
EventType type() default EventType.PRE;
Priority priority() default Priority.MEDIUM;
}

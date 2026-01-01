package dev.dov.jobless.client.events.api;

import dev.dov.jobless.client.util.impl.useful.Priority;

import java.lang.reflect.Method;
import java.util.*;

public class EventBus {

    private final Map<Class<?>, List<ListenerMethod>> listeners = new HashMap<>();

    public void register(Object object) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            EventListener annot = method.getAnnotation(EventListener.class);
            if (annot == null) continue;

            Class<?>[] args = method.getParameterTypes();
            if (args.length != 1 || !Event.class.isAssignableFrom(args[0])) continue;

            Class<?> clazz = args[0];
            method.setAccessible(true);

            listeners
                    .computeIfAbsent(clazz, a -> new ArrayList<>())
                    .add(new ListenerMethod(object, method, annot.priority(), annot.type()));

            listeners.get(clazz)
                    .sort(Comparator.comparingInt(l -> l.priority.getLevel()));
        }
    }

    public void unregister(Object object) {
        for (List<ListenerMethod> list : listeners.values()) {
            list.removeIf(listener -> listener.object == object);
        }
    }

    public void fire(Event event, EventType type) {
        List<ListenerMethod> all = listeners.getOrDefault(event.getClass(), Collections.emptyList());
        for (ListenerMethod listener : all) {
            if (listener.type == type || listener.type == EventType.ALL) {
                try {
                    listener.method.invoke(listener.object, event);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void pre(Event event) {
        fire(event, EventType.PRE);
    }

    public void post(Event event) {
        fire(event, EventType.POST);
    }

    private record ListenerMethod(Object object, Method method, Priority priority, EventType type) {}
}

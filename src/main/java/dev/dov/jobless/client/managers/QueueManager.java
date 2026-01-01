package dev.dov.jobless.client.managers;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.util.impl.useful.Priority;
import dev.dov.jobless.client.events.impl.TickEvent;
import dev.dov.jobless.client.util.impl.useful.Pair;

import java.util.Comparator;
import java.util.PriorityQueue;

public class QueueManager {

    private record QueueAction(Runnable action, Pair<Long, Long> ticks, long id) {}

    private final PriorityQueue<QueueAction> queue = new PriorityQueue<>(
            Comparator.comparingLong((QueueAction a) -> a.ticks.getFirst())
                    .thenComparingLong(a -> a.id)
    );

    private long ticks = 0;
    private long ids = 0;

    public QueueManager() {
        Client.getInstance().getEventBus().register(this);
    }

    public void queue(Runnable action, int delayTicks) {
        long start = this.ticks + delayTicks;
        queue.add(new QueueAction(action, new Pair<>(start, start), ids++));
    }

    public void queue(Runnable action, int startAfter, int forTicks) {
        long start = this.ticks + startAfter;
        long end = start + forTicks;
        queue.add(new QueueAction(action, new Pair<>(start, end), ids++));
    }

    @EventListener(priority = Priority.HIGHEST)
    public void event(TickEvent event) {
        ticks++;

        while (!queue.isEmpty() && queue.peek().ticks.getFirst() <= ticks) {
            QueueAction a = queue.poll();

            if (ticks <= a.ticks.getSecond()) {
                a.action.run();

                if (ticks < a.ticks.getSecond()) {
                    queue.add(new QueueAction(
                            a.action,
                            new Pair<>(ticks + 1, a.ticks.getSecond()),
                            a.id
                    ));
                }
            }
        }
    }
}

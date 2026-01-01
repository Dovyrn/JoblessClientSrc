package dev.dov.jobless.client.util.impl.useful;

import lombok.Getter;

public enum Priority {
    HIGHEST(1),
    HIGH(2),
    MEDIUM(3),
    LOW(4),
    LOWEST(5);
    @Getter
    private final int level;
    Priority(int level) {
        this.level = level;
    }

}

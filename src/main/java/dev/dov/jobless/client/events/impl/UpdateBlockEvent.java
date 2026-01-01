package dev.dov.jobless.client.events.impl;

import dev.dov.jobless.client.events.api.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

@Getter
@AllArgsConstructor
public class UpdateBlockEvent extends Event {
    private final BlockPos pos;
    private final BlockState state;
}

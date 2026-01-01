package dev.dov.jobless.client.render.voxel.api;

import dev.dov.jobless.client.Client;
import lombok.Getter;

public abstract class BaseVoxelRenderer {

    @Getter
    protected BaseChunkManager chunkManager;

    public BaseVoxelRenderer() {
        Client.getInstance().getEventBus().register(this);
    }

    protected abstract void init();
}

package dev.dov.jobless.client.render.voxel.api;

import dev.dov.jobless.client.render.voxel.RenderChunk;

import java.awt.*;
import java.util.Iterator;

public abstract class BaseChunkManager {

    public abstract void addChunk(RenderChunk chunk);

    public abstract void clear();

    public abstract void addBlock(int x, int y, int z, Color color);

    public abstract void removeBlock(int x, int y, int z);

    public abstract void removeChunks(Iterator<RenderChunk> chunks);
}

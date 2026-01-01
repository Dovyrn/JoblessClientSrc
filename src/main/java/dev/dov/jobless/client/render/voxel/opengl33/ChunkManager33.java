package dev.dov.jobless.client.render.voxel.opengl33;

import dev.dov.jobless.client.render.voxel.BuiltChunk;
import dev.dov.jobless.client.render.voxel.RenderChunk;
import dev.dov.jobless.client.render.voxel.api.BaseChunkManager;
import dev.dov.jobless.client.util.Globals;
import lombok.Getter;

import java.awt.*;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChunkManager33 extends BaseChunkManager implements Globals {

    @Getter
    private final Map<Long, BuiltChunk> chunks = new ConcurrentHashMap<>();

    public long getKey(int x, int y, int z) {
        long lx = x & 0xFFFFL;
        long ly = y & 0xFFFFL;
        long lz = z & 0xFFFFL;
        return (lx << 32) | (ly << 16) | lz;
    }

    private BuiltChunk getOrCreateChunk(int x, int y, int z) {
        int cx = (x / 16) * 16;
        int cy = (y / 16) * 16;
        int cz = (z / 16) * 16;
        long key = getKey(cx, cy, cz);
        return chunks.computeIfAbsent(key, k -> new BuiltChunk(new RenderChunk(cx, cy, cz, new int[4096])));
    }

    private BuiltChunk getChunk(int x, int y, int z) {
        int cx = (x / 16) * 16;
        int cy = (y / 16) * 16;
        int cz = (z / 16) * 16;
        return chunks.get(getKey(cx, cy, cz));
    }

    @Override
    public void addBlock(int x, int y, int z, Color color) {
        BuiltChunk chunk = getOrCreateChunk(x, y, z);
        chunk.setColor(x % 16, y % 16, z % 16, color.getRGB());
    }

    @Override
    public void removeBlock(int x, int y, int z) {
        BuiltChunk chunk = getChunk(x, y, z);
        if (chunk != null)
            chunk.setColor(x % 16, y % 16, z % 16, 0);
    }

    @Override
    public void addChunk(RenderChunk chunk) {
        long key = getKey(chunk.getX(), chunk.getY(), chunk.getZ());
        chunks.put(key, new BuiltChunk(chunk));
    }

    @Override
    public void clear() {
        chunks.clear();
    }

    @Override
    public void removeChunks(Iterator<RenderChunk> chunks) {
        while (chunks.hasNext()) {
            RenderChunk c = chunks.next();
            this.chunks.remove(getKey(c.getX(), c.getY(), c.getZ()));
        }
    }

}

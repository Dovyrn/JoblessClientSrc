package dev.dov.jobless.client.render.voxel.opengl46;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.render.voxel.BuiltChunk;
import dev.dov.jobless.client.render.voxel.RenderChunk;
import dev.dov.jobless.client.render.voxel.api.BaseChunkManager;
import lombok.Getter;
import org.lwjgl.BufferUtils;

import java.awt.*;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.lwjgl.opengl.GL46.*;

public class ChunkManager46 extends BaseChunkManager {

    @Getter
    private final Map<BuiltChunk, Integer> chunks = new ConcurrentHashMap<>();
    @Getter
    private final AtomicInteger index = new AtomicInteger(0);

    @Getter
    private static final int chunkSize = 4096;
    @Getter
    private static final int stride = 8;
    @Getter
    private static final int maxChunks = 35000;

    private final ByteBuffer buffer;

    @Getter
    private int ssbo;
    private final ByteBuffer ssboBuffer;

    private final VoxelRenderer46 voxelRenderer;

    public ChunkManager46(VoxelRenderer46 voxelRenderer) {
        this.voxelRenderer = voxelRenderer;
        buffer = BufferUtils.createByteBuffer(chunkSize * stride);
        ssboBuffer = BufferUtils.createByteBuffer(32);
    }

    public void init() {
        ssbo = glGenBuffers();
        glBindBuffer(GL_SHADER_STORAGE_BUFFER, ssbo);
        glBufferData(GL_SHADER_STORAGE_BUFFER, (long) maxChunks * 32, GL_DYNAMIC_DRAW);
        glBindBuffer(GL_SHADER_STORAGE_BUFFER, 0);
    }

    private int getOffset(int slot) {
        return slot * chunkSize * stride;
    }

    private long getKey(int x, int y, int z) {
        long lx = x & 0xFFFFL;
        long ly = y & 0xFFFFL;
        long lz = z & 0xFFFFL;
        return (lx << 32) | (ly << 16) | lz;
    }

    private BuiltChunk getOrCreateChunk(int x, int y, int z) {
        int cx = (x / 16) * 16;
        int cy = (y / 16) * 16;
        int cz = (z / 16) * 16;
        for (BuiltChunk chunk : chunks.keySet()) {
            if (chunk.getX() == cx && chunk.getY() == cy && chunk.getZ() == cz) {
                return chunk;
            }
        }
        RenderChunk rc = new RenderChunk(cx, cy, cz, new int[4096]);
        BuiltChunk built = new BuiltChunk(rc);
        int slot = index.getAndIncrement();
        if (slot >= maxChunks) {
            index.decrementAndGet();
            return null;
        }
        chunks.put(built, slot);
        return built;
    }

    private BuiltChunk getChunk(int x, int y, int z) {
        int cx = (x / 16) * 16;
        int cy = (y / 16) * 16;
        int cz = (z / 16) * 16;
        for (BuiltChunk chunk : chunks.keySet()) {
            if (chunk.getX() == cx && chunk.getY() == cy && chunk.getZ() == cz) {
                return chunk;
            }
        }
        return null;
    }

    @Override
    public void addBlock(int x, int y, int z, Color color) {
        BuiltChunk chunk = getOrCreateChunk(x, y, z);
        if (chunk != null) {
            chunk.setColor(x % 16, y % 16, z % 16, color.getRGB());
            Integer slot = chunks.get(chunk);
            if (slot != null) {
                updateBuffer(chunk, slot);
            }
        }
    }

    @Override
    public void removeBlock(int x, int y, int z) {
        BuiltChunk chunk = getChunk(x, y, z);
        if (chunk != null) {
            chunk.setColor(x % 16, y % 16, z % 16, 0);
            Integer slot = chunks.get(chunk);
            if (slot != null) {
                updateBuffer(chunk, slot);
            }
        }
    }

    @Override
    public void addChunk(RenderChunk chunk) {
        int slot = index.getAndIncrement();
        if (slot >= maxChunks) {
            index.decrementAndGet();
            return;
        }
        BuiltChunk built = new BuiltChunk(chunk);
        chunks.put(built, slot);
        updateBuffer(built, slot);
    }

    @Override
    public void removeChunks(Iterator<RenderChunk> chunksToRemove) {
        while (chunksToRemove.hasNext()) {
            RenderChunk c = chunksToRemove.next();
            BuiltChunk toRemove = null;
            for (BuiltChunk chunk : chunks.keySet()) {
                if (chunk.getX() == c.getX() && chunk.getY() == c.getY() && chunk.getZ() == c.getZ()) {
                    toRemove = chunk;
                    break;
                }
            }
            if (toRemove != null) {
                chunks.remove(toRemove);
            }
        }
    }

    private void updateBuffer(BuiltChunk chunk, int slot) {
        RenderSystem.recordRenderCall(() -> {
            if (ssbo == 0)
                init();

            buffer.clear();
            int count = chunk.getVertices().size();
            chunk.getVertices().forEach(buffer::putLong);
            buffer.flip();

            int offset = getOffset(slot);

            glBindBuffer(GL_ARRAY_BUFFER, voxelRenderer.getVbo());
            glBufferSubData(GL_ARRAY_BUFFER, offset, buffer);
            glBindBuffer(GL_ARRAY_BUFFER, 0);

            chunk.getVertices().clear();

            ssboBuffer.clear();
            ssboBuffer.putFloat(chunk.getX());
            ssboBuffer.putFloat(chunk.getY());
            ssboBuffer.putFloat(chunk.getZ());
            ssboBuffer.putFloat(0);

            ssboBuffer.putInt(count);
            ssboBuffer.putInt(slot * 4096);
            ssboBuffer.putInt(0);
            ssboBuffer.putInt(0);

            ssboBuffer.flip();

            glBindBuffer(GL_SHADER_STORAGE_BUFFER, ssbo);
            glBufferSubData(GL_SHADER_STORAGE_BUFFER, (long) slot * 32, ssboBuffer);
            glBindBuffer(GL_SHADER_STORAGE_BUFFER, 0);
        });
    }

    @Override
    public void clear() {
        if (chunks.isEmpty())
            return;
        RenderSystem.recordRenderCall(() -> {
            chunks.clear();
            index.set(0);

            glBindBuffer(GL_ARRAY_BUFFER, voxelRenderer.getVbo());
            glBufferData(GL_ARRAY_BUFFER, (long) maxChunks * chunkSize * stride, GL_DYNAMIC_DRAW);
            glBindBuffer(GL_ARRAY_BUFFER, 0);

            glBindBuffer(GL_SHADER_STORAGE_BUFFER, ssbo);
            glBufferData(GL_SHADER_STORAGE_BUFFER, (long) maxChunks * 32, GL_DYNAMIC_DRAW);
            glBindBuffer(GL_SHADER_STORAGE_BUFFER, 0);
        });
    }
}
package dev.dov.jobless.client.render.voxel.opengl33;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.FrustumEvent;
import dev.dov.jobless.client.events.impl.Render3DEvent;
import dev.dov.jobless.client.render.shader.api.GLShaderUniforms;
import dev.dov.jobless.client.render.voxel.BuiltChunk;
import dev.dov.jobless.client.render.voxel.api.BaseVoxelRenderer;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.render.ShaderUtil;
import net.minecraft.client.render.Frustum;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;

import java.nio.ByteBuffer;
import java.util.List;

import static org.lwjgl.opengl.GL33.*;

public class VoxelRenderer33 extends BaseVoxelRenderer  {

    private int vao, vbo;
    private int program = -1;

    private ByteBuffer vertexBuffer;
    private static final int max = 10_000_000;
    private static final int stride = (2 * Integer.BYTES) + (3 * Float.BYTES);

    public VoxelRenderer33() {
        super();
        chunkManager = new ChunkManager33();
    }

    @Override
    protected void init() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        glBufferData(GL_ARRAY_BUFFER, (long) max * stride, GL_DYNAMIC_DRAW);

        vertexBuffer = BufferUtils.createByteBuffer(max * stride);

        glEnableVertexAttribArray(0);
        glVertexAttribIPointer(0, 2, GL_UNSIGNED_INT, stride, 0L);
        glVertexAttribDivisor(0, 1);

        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, stride, Long.BYTES);
        glVertexAttribDivisor(1, 1);

        glBindVertexArray(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
    }

    private Frustum frustum;

    @EventListener
    public void event(FrustumEvent event) {
        this.frustum = event.getFrustum();
    }

    @EventListener
    public void render(Render3DEvent event) {
        ChunkManager33 cm = (ChunkManager33) chunkManager;
        if (cm.getChunks().isEmpty())
            return;
        if (frustum == null)
            return;
        if (program == -1)
            program = ShaderUtil.createShader("beta/opengl33/block.frag", "beta/opengl33/block.vert");
        if (vao == 0)
            init();
        Matrix4f projectionMatrix = RenderSystem.getProjectionMatrix();

        glUseProgram(program);
        GLShaderUniforms.uniformMatrix4f(program, "modelView", event.getStack().peek().getPositionMatrix());
        GLShaderUniforms.uniformMatrix4f(program, "projection", projectionMatrix);

        glBindVertexArray(vao);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        vertexBuffer.clear();

        long count = 0;

        for (BuiltChunk chunk : cm.getChunks().values()) {
            if (!chunk.isVisible(frustum))
                continue;

            List<Long> vertices = chunk.getVertices();
            if (vertices.isEmpty())
                continue;

            int vertexCount = vertices.size();
            if (count + vertexCount > max) {
                draw(count);
                count = 0;
            }

            for (long data : vertices) {
                vertexBuffer.putLong(data);
                vertexBuffer.putFloat(chunk.getX());
                vertexBuffer.putFloat(chunk.getY());
                vertexBuffer.putFloat(chunk.getZ());
            }

            count += vertexCount;
        }

        draw(count);

        glDisable(GL_BLEND);
        glBindVertexArray(0);
        glUseProgram(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
    }

    private void draw(long instanceCount) {
        if (instanceCount == 0)
            return;
        vertexBuffer.flip();
        glBufferSubData(GL_ARRAY_BUFFER, 0, vertexBuffer);
        glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, (int) instanceCount);
        vertexBuffer.clear();
    }
}
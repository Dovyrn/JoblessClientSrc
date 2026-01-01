package dev.dov.jobless.client.render.voxel.opengl46;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.Render3DEvent;
import dev.dov.jobless.client.render.shader.api.GLShaderUniforms;
import dev.dov.jobless.client.render.voxel.api.BaseVoxelRenderer;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.render.ShaderUtil;
import lombok.Getter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;

import static org.lwjgl.opengl.ARBIndirectParameters.GL_PARAMETER_BUFFER_ARB;
import static org.lwjgl.opengl.GL46.*;

public class VoxelRenderer46 extends BaseVoxelRenderer {

    private int vao, indirectBuffer, ssbo, countBuffer;
    @Getter
    private int vbo;
    private int voxelProgram = -1, cullProgram = -1;

    private Framebuffer fbo = null;

    public VoxelRenderer46() {
        super();
    }

    @Override
    protected void init() {
        vao = glGenVertexArrays();
        vbo = glGenBuffers();
        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        long size = (long) ChunkManager46.getMaxChunks() * ChunkManager46.getChunkSize() * ChunkManager46.getStride();
        glBufferData(GL_ARRAY_BUFFER, size, GL_DYNAMIC_DRAW);

        glEnableVertexAttribArray(0);
        glVertexAttribIPointer(0, 2, GL_UNSIGNED_INT, 8, 0);
        glVertexAttribDivisor(0, 1);

        glDisableVertexAttribArray(1);

        indirectBuffer = glGenBuffers();
        glBindBuffer(GL_DRAW_INDIRECT_BUFFER, indirectBuffer);
        glBufferData(GL_DRAW_INDIRECT_BUFFER, 35000L * 16, GL_DYNAMIC_DRAW);

        ssbo = glGenBuffers();
        glBindBuffer(GL_SHADER_STORAGE_BUFFER, ssbo);
        glBufferData(GL_SHADER_STORAGE_BUFFER, 35000L * 16, GL_DYNAMIC_DRAW);

        countBuffer = glGenBuffers();
        glBindBuffer(GL_ATOMIC_COUNTER_BUFFER, countBuffer);
        glBufferData(GL_ATOMIC_COUNTER_BUFFER, 4, GL_DYNAMIC_DRAW);

        chunkManager = new ChunkManager46(this);
        ((ChunkManager46) chunkManager).init();
    }

    @EventListener
    public void render(Render3DEvent event) {
        ChunkManager46 cm = (ChunkManager46) chunkManager;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (cm == null) {
            if (vao == 0)
                init();
            cm = (ChunkManager46) chunkManager;
        }
        int total = cm.getIndex().get();
        if (total == 0)
            return;
        if (vao == 0)
            init();
        if (voxelProgram == -1) {
            voxelProgram = ShaderUtil.createShader("beta/opengl46/block.frag", "beta/opengl46/block.vert");
            cullProgram = ShaderUtil.createComputeShader("beta/opengl46/cull.comp");
        }

        int width = mc.getFramebuffer().textureWidth;
        int height = mc.getFramebuffer().textureHeight;

        if (fbo == null) {
            fbo = new SimpleFramebuffer(width, height, true);
        } else if (fbo.textureWidth != width || fbo.textureHeight != height) {
            fbo.delete();
            fbo = new SimpleFramebuffer(width, height, true);
        } else {
            fbo.clear();
        }

        fbo.setClearColor(0f, 0f, 0f, 0f);

        Matrix4f mvp = RenderSystem.getProjectionMatrix().mul(event.getStack().peek().getPositionMatrix());

        fbo.beginWrite(true);

        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glDepthMask(true);
        glClear(GL_DEPTH_BUFFER_BIT);

        glUseProgram(cullProgram);
        glBindBufferBase(GL_ATOMIC_COUNTER_BUFFER, 3, countBuffer);
        int[] zero = { 0 };
        glClearBufferSubData(GL_ATOMIC_COUNTER_BUFFER, GL_R32UI, 0, 4, GL_RED_INTEGER, GL_UNSIGNED_INT, zero);

        GLShaderUniforms.uniformMatrix4f(cullProgram, "mvp", mvp);
        GLShaderUniforms.uniform1ui(cullProgram, "total", total);

        glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 0, cm.getSsbo());
        glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 1, indirectBuffer);
        glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 2, ssbo);

        glDispatchCompute((total + 63) / 64, 1, 1);
        glMemoryBarrier(GL_COMMAND_BARRIER_BIT | GL_SHADER_STORAGE_BARRIER_BIT | GL_ATOMIC_COUNTER_BARRIER_BIT);

        glUseProgram(voxelProgram);
        GLShaderUniforms.uniformMatrix4f(voxelProgram, "mvp", mvp);

        glBindVertexArray(vao);
        glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 0, ssbo);
        glBindBuffer(GL_DRAW_INDIRECT_BUFFER, indirectBuffer);
        glBindBuffer(GL_PARAMETER_BUFFER_ARB, countBuffer);

        glEnable(GL_CULL_FACE);

        glMultiDrawArraysIndirectCount(GL_TRIANGLE_STRIP, 0, 0, total, 0);

        glBindBuffer(GL_PARAMETER_BUFFER_ARB, 0);
        glBindVertexArray(0);
        glUseProgram(0);

        fbo.endWrite();

        mc.getFramebuffer().beginWrite(true);
        glEnable(GL_BLEND);
        glDisable(GL_DEPTH_TEST);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        fbo.drawInternal(width, height);
        glDisable(GL_BLEND);
    }
}

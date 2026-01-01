package dev.dov.jobless.client.util;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.font.Fonts;
import dev.dov.jobless.client.gui.JoblessGui;
import dev.dov.jobless.client.managers.*;
import dev.dov.jobless.client.render.voxel.api.BaseChunkManager;
import dev.dov.jobless.client.render.voxel.api.BaseVoxelRenderer;
import dev.dov.jobless.client.render.voxel.opengl33.VoxelRenderer33;
import dev.dov.jobless.client.render.shader.api.GLShaders;
import dev.dov.jobless.client.render.shader.impl.post.BlurProgram;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public interface Globals {

    ExecutorService threadPool = Executors.newCachedThreadPool();
    MinecraftClient mc = MinecraftClient.getInstance();
    RotationManager rotManager = Client.getInstance().getRotationManager();
    TargetManager targetManager = Client.getInstance().getTargetManager();
    ModuleManager moduleManager = Client.getInstance().getModuleManager();
    QueueManager qm = Client.getInstance().getQueueManager();
    JoblessGui gui = Client.getInstance().getClickGui();
    BaseVoxelRenderer voxelRenderer = Client.getInstance().getVoxelRenderer();
    BaseChunkManager chunkManager = Client.getInstance().getChunkManager();
    Fonts font = Client.getInstance().getFonts();
    Window wd = mc.getWindow();
    BlurProgram bp = GLShaders.Post.bp;


}

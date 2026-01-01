package dev.dov.jobless.client.modules.impl.visual;

import dev.dov.jobless.client.events.api.EventListener;
import dev.dov.jobless.client.events.impl.FrustumEvent;
import dev.dov.jobless.client.mixin.IClientChunkManager;
import dev.dov.jobless.client.mixin.IPalettedContainer;
import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.Category;
import dev.dov.jobless.client.modules.api.settings.impl.BooleanSetting;
import dev.dov.jobless.client.render.voxel.RenderChunk;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.stream.IntStream;

public class Search extends BaseModule {

    public final Map<Block, Integer> enabledBlocks = new HashMap<>();

    private final BooleanSetting tracers = new BooleanSetting(this,"Tracers",true);
    private final BooleanSetting grouping = new BooleanSetting(this,"Group Tracers",true).depends(s->tracers.getValue());

    public Search() {
        super("Search", "Renders selected blocks", Category.VISUAL);
    }

    @Override
    protected void onEnable() {
        enabledBlocks.clear();
        enabledBlocks.put(Blocks.DIAMOND_ORE , ColorUtils.withAlpha(Color.ORANGE,255).getRGB());
        search();
        debug(GL11.glGetString(GL11.GL_VERSION));
    }

    @Override
    protected void onDisable() {
        chunkManager.clear();
    }

    Frustum frustum;
    @EventListener
    public void event(FrustumEvent event) {
        frustum = event.getFrustum();
    }

    long amount = 0;

    private void search(WorldChunk chunk) {
        ChunkSection[] sections = chunk.getSectionArray();
        ChunkPos chunkPos = chunk.getPos();
        int chunkX = chunkPos.getStartX();
        int chunkZ = chunkPos.getStartZ();
        IntStream.range(0,sections.length)
                        .parallel()
                        .forEach(i->{

                ChunkSection section = sections[i];
                amount+=(1<<12);
                if (section == null || section.isEmpty()) {
                    return;
                };

                PalettedContainer<BlockState> states = section.getBlockStateContainer();

                if (!states.hasAny(s -> enabledBlocks.containsKey(s.getBlock()))) return;

                int sectionY = chunk.sectionIndexToCoord(i);
                int[] colors = new int[4096];

                for (int j = 0; j < 4096; j++) {
                    @SuppressWarnings("unchecked")
                    BlockState state = ((IPalettedContainer<BlockState>) states).getIndex(j);
                    colors[j] = enabledBlocks.getOrDefault(state.getBlock(), 0);
                }
                chunkManager.addChunk(new RenderChunk(chunkX, sectionY * 16, chunkZ, colors));
            });

    }

    int[] dx = { 1, -1,  0,  0,  0,  0 };
    int[] dy = { 0,  0,  1, -1,  0,  0 };
    int[] dz = { 0,  0,  0,  0,  1, -1 };

    private void dfs(int x, int y, int z, int[] grid, boolean[] visited, int block) {
        if (x < 0 || x >= 16 || y < 0 || y >= 16 || z < 0 || z >= 16) return;
        int index = (z << 8) | (y << 4) | x;
        if (grid[index] != block) return;
        if (visited[index]) return;
        visited[index] = true;

        for (int i = 0; i < 6; i++) {
            dfs(x + dx[i], y + dy[i], z + dz[i], grid, visited, block);
        }
    }

    public void search() {
        if (mc.world == null) return;
        threadPool.submit(() -> {
            amount = 0;
            AtomicReferenceArray<WorldChunk> chunks = ((IClientChunkManager) mc.world.getChunkManager()).getChunks().chunks;
            chunkManager.clear();
            long a = System.nanoTime();
            IntStream.range(0, chunks.length())
                    .parallel()
                    .mapToObj(chunks::get)
                    .filter(Objects::nonNull)
                    .forEach(this::search);
            debug("TIME : " + (System.nanoTime() - a));
            debug("AMOUNT : " + amount);
        });
    }
}
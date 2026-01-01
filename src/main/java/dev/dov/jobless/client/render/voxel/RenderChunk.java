package dev.dov.jobless.client.render.voxel;

import lombok.Getter;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;

public class RenderChunk extends Vec3i {
    @Getter
    private final int[] colors;

    private final Box box;

    public RenderChunk(int x, int y, int z, int[] colors) {
        super(x, y, z);
        this.colors = colors;
        box = new Box(x, y, z, x + 16, y + 16, z + 16);
    }

    public boolean isVisible(Frustum frustum) {
        return frustum.isVisible(box);
    }

    public int getColor(int x, int y, int z) {
        return colors[computeIndex(x, y, z)];
    }

    public void setColor(int x, int y, int z, int color) {
        int i = computeIndex(x, y, z);
        if (i >= 0) {
            colors[i] = color;
        }
    }

    public static int computeIndex(int x, int y, int z) {
        if (x < 0 || x >= 16 || y < 0 || y >= 16 || z < 0 || z >= 16) {
            return -1;
        }
        return ((y << 8) | (z << 4) | x);
    }

}

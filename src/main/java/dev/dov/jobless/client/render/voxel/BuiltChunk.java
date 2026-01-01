package dev.dov.jobless.client.render.voxel;

import java.util.List;

public class BuiltChunk extends RenderChunk {

    private List<Long> vertices;
    private boolean dirty = false;

    public BuiltChunk(RenderChunk chunk) {
        super(chunk.getX(), chunk.getY(), chunk.getZ(), chunk.getColors());
        this.vertices = BinaryGreedyMesher.buildMesh(this);
    }

    public List<Long> getVertices() {
        if (dirty) {
            this.vertices = BinaryGreedyMesher.buildMesh(this);
            dirty = false;
        }
        return this.vertices;
    }

    @Override
    public void setColor(int x, int y, int z, int color) {
        int i = computeIndex(x, y, z);
        if (i >= 0) {
            dirty = (color != getColors()[i]);
            getColors()[i] = color;
        }
    }
}
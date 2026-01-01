package dev.dov.jobless.client.render.engine;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.util.Globals;
import lombok.experimental.UtilityClass;
import net.minecraft.client.gl.*;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;

import java.awt.*;


@UtilityClass
public class Render3DEngine implements Globals {
    private static final int[][] faceIndices = {
            {0, 3, 2, 2, 1, 0},
            {4, 5, 6, 6, 7, 4},
            {0, 1, 5, 5, 4, 0},
            {3, 7, 6, 6, 2, 3},
            {0, 4, 7, 7, 3, 0},
            {1, 2, 6, 6, 5, 1}
    };



    public BufferBuilder setup() {
        RenderSystem.enableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        return Tessellator.getInstance().begin(
                VertexFormat.DrawMode.TRIANGLES,
                VertexFormats.POSITION_COLOR
        );
    }

    public void end() {
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public void renderFilledBox(MatrixStack stack, Box box, Color color) {
        BufferBuilder bb = setup();

        for (Direction direction : Direction.values()) {
            vertexFace(bb, stack.peek().getPositionMatrix(), box, direction,color);
        }

        BufferRenderer.drawWithGlobalProgram(bb.end());

        end();
    }

    public void renderFace(MatrixStack stack, Box box, Color color,Direction direction) {
        BufferBuilder bb = setup();
        vertexFace(bb,stack.peek().getPositionMatrix(),box,direction,color);
        BufferRenderer.drawWithGlobalProgram(bb.end());
        end();
    }


    public void vertexFace(BufferBuilder bufferBuilder, Matrix4f matrix, Box box, Direction direction,Color color) {
        for (int i : faceIndices[direction.getId()]) {
            float y = (i < 4) ? (float)box.minY : (float)box.maxY;
            int index = i % 4;
            float x = (index == 1 || index == 2) ? (float)box.maxX : (float)box.minX;
            float z = (index == 2 || index == 3) ? (float)box.maxZ : (float)box.minZ;
            bufferBuilder.vertex(matrix, x, y, z).color((float)color.getRed() / 255f,
                    (float)color.getGreen() / 255f,
                    (float)color.getBlue() / 255f,
                    (float)color.getAlpha() / 255f);
        }
    }

    public void vertexFace(BufferBuilder bufferBuilder, Matrix4f matrix, BlockPos pos, Direction direction, Color color) {
        for (int i : faceIndices[direction.getId()]) {
            float y = pos.getY() + ((i < 4) ? 0 : 1);
            int index = i % 4;
            float x = pos.getX() + ((index == 1 || index == 2) ? 1 : 0);
            float z = pos.getZ() + ((index == 2 || index == 3) ? 1 : 0);
            bufferBuilder.vertex(matrix, x, y, z).color((float)color.getRed() / 255f,
                    (float)color.getGreen() / 255f,
                    (float)color.getBlue() / 255f,
                    (float)color.getAlpha() / 255f);
        }
    }



}
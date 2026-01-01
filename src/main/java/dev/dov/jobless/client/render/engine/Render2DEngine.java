package dev.dov.jobless.client.render.engine;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.render.shader.api.GLShaders;
import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.color.ColorUtils;
import dev.dov.jobless.client.util.impl.render.RenderUtil;
import lombok.experimental.UtilityClass;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.awt.*;

@UtilityClass
public final class Render2DEngine implements Globals {

    public void start() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
    }

    public void stop() {
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    public void rectangle(MatrixStack matrices, final float x, final float y, final float width, final float height, final Color color) {
        start();

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float r = color != null ? color.getRed() / 255f : 1f;
        float g = color != null ? color.getGreen() / 255f : 1f;
        float b = color != null ? color.getBlue() / 255f : 1f;
        float a = color != null ? color.getAlpha() / 255f : 1f;

        bufferBuilder.vertex(matrix, x, y, 0).color(r, g, b, a);
        bufferBuilder.vertex(matrix, x + width, y, 0).color(r, g, b, a);
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(r, g, b, a);
        bufferBuilder.vertex(matrix, x, y + height, 0).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        stop();
    }



    public void verticalGradient(MatrixStack matrices, final float x, final float y, final float width, final float height, final Color topColor, final Color bottomColor) {
        start();

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float tr = topColor.getRed() / 255f;
        float tg = topColor.getGreen() / 255f;
        float tb = topColor.getBlue() / 255f;
        float ta = topColor.getAlpha() / 255f;

        float br = bottomColor.getRed() / 255f;
        float bg = bottomColor.getGreen() / 255f;
        float bb = bottomColor.getBlue() / 255f;
        float ba = bottomColor.getAlpha() / 255f;

        bufferBuilder.vertex(matrix, x, y, 0).color(tr, tg, tb, ta);
        bufferBuilder.vertex(matrix, x + width, y, 0).color(tr, tg, tb, ta);
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(br, bg, bb, ba);
        bufferBuilder.vertex(matrix, x, y + height, 0).color(br, bg, bb, ba);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        stop();
    }

    public void horizontalGradient(MatrixStack matrices, final float x, final float y, final float width, final float height, final Color leftColor, final Color rightColor) {
        start();

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float lr = leftColor.getRed() / 255f;
        float lg = leftColor.getGreen() / 255f;
        float lb = leftColor.getBlue() / 255f;
        float la = leftColor.getAlpha() / 255f;

        float rr = rightColor.getRed() / 255f;
        float rg = rightColor.getGreen() / 255f;
        float rb = rightColor.getBlue() / 255f;
        float ra = rightColor.getAlpha() / 255f;

        bufferBuilder.vertex(matrix, x, y, 0).color(lr, lg, lb, la);
        bufferBuilder.vertex(matrix, x, y + height, 0).color(lr, lg, lb, la);
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(rr, rg, rb, ra);
        bufferBuilder.vertex(matrix, x + width, y, 0).color(rr, rg, rb, ra);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        stop();
    }


    public void image(MatrixStack matrices, final int texture, final float x, final float y, final float width, final float height, final Color color) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX);
        RenderSystem.setShaderTexture(0, texture);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);

        bufferBuilder.vertex(matrix, x, y + height, 0).texture(0, 1);
        bufferBuilder.vertex(matrix, x + width, y + height, 0).texture(1, 1);
        bufferBuilder.vertex(matrix, x + width, y, 0).texture(1, 0);
        bufferBuilder.vertex(matrix, x, y, 0).texture(0, 0);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }


    public static void dropShadow(MatrixStack stack, final int loops, final float x, final float y, final float width, final float height, final float opacity, final float edgeRadius) {
        for (float margin = 0; margin <= loops / 2f; margin += 0.5f) {
            roundedRectangle(stack, x - margin / 2f, y - margin / 2f,
                    width + margin, height + margin, edgeRadius,
                    new Color(0, 0, 0, (int) Math.max(0.5f, (opacity - margin * 1.2) / 5.5f)));
        }
    }



    public static void drawRoundedGradientRect(MatrixStack stack, float x, float y, float width, float height, float radius, Color topLeft, Color topRight, Color bottomLeft, Color bottomRight) {
        GLShaders.Core.roundedRect.draw(stack, x, y, width, height, radius, radius, radius, radius, topLeft, topRight, bottomLeft, bottomRight);
    }

    public static void drawRoundedGradientRect(MatrixStack stack, float x, float y, float width, float height, float radius, Color firstColor, Color secondColor, boolean vertical) {
        if (vertical) {
            drawRoundedGradientRect(stack, x, y, width, height, radius, firstColor, firstColor, secondColor, secondColor);
        } else {
            drawRoundedGradientRect(stack, x, y, width, height, radius, firstColor, secondColor,firstColor, secondColor);
        }
    }
    public static void drawSeparator(MatrixStack stack, float x, float y, float width, float height, Color color) {
        horizontalGradient(stack,
                x, y, width / 2, height, ColorUtils.withAlpha(color,0),
                color);
        horizontalGradient(stack,
                x + width / 2, y, width / 2, height, color, ColorUtils.withAlpha(color,0));
    }
    public void roundedRectangle(MatrixStack stack, float x, float y, float width, float height, float radius, Color color) {
        GLShaders.Core.roundedRect.draw(stack, x, y, width, height, radius, radius, radius, radius, color, color, color, color);
    }

    public void roundedRectangle(MatrixStack stack, float x, float y, float width, float height, float topLeft, float topRight, float bottomLeft, float bottomRight, Color color) {
        GLShaders.Core.roundedRect.draw(stack, x, y, width, height, topLeft, topRight, bottomLeft, bottomRight, color, color, color, color);
    }


    public void roundedImage(MatrixStack stack, Identifier texture, float x, float y, float width, float height, float radius){
        GLShaders.Core.roundedImage.draw(stack, RenderUtil.getGlId(texture), x, y, width, height, radius);
    }
    


    public void roundedImage(MatrixStack stack, int texture, float x, float y, float width, float height, float radius){
        GLShaders.Core.roundedImage.draw(stack, texture, x, y, width, height, radius);
    }




}
package dev.dov.jobless.client.render.shader.impl.core;

import dev.dov.jobless.client.render.shader.api.CoreShader;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.awt.*;

public class RoundedImageShader extends CoreShader {

    Uniform size, radius;

    public RoundedImageShader() {
        super("rounded_image", VertexFormats.POSITION_TEXTURE_COLOR);
    }

    @Override
    protected void initUniforms() {
        size = program.getUniform("u_size");
        radius = program.getUniform("u_radius");
    }

    public void draw(MatrixStack stack, int texture, float x, float y, float width, float height, float cornerRadius) {
        draw(stack, texture, x, y, width, height, cornerRadius, cornerRadius, cornerRadius, cornerRadius, Color.WHITE, 0, 0, 1, 1);
    }

    public void draw(MatrixStack stack, int texture, float x, float y, float width, float height,
                     float topLeft, float topRight, float bottomLeft, float bottomRight) {
        draw(stack, texture, x, y, width, height, topLeft, topRight, bottomLeft, bottomRight, Color.WHITE, 0, 0, 1, 1);
    }

    public void draw(MatrixStack stack, int texture, float x, float y, float width, float height,
                     float cornerRadius, Color color) {
        draw(stack, texture, x, y, width, height, cornerRadius, cornerRadius, cornerRadius, cornerRadius, color, 0, 0, 1, 1);
    }


    public void draw(MatrixStack stack, int texture, float x, float y, float width, float height,
                     float topLeft, float topRight, float bottomLeft, float bottomRight, Color color,
                     float u0, float v0, float u1, float v1) {

        if (program == null) load();

        BufferBuilder bb = beginBuffer();
        
        Matrix4f m = stack.peek().getPositionMatrix();
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = color.getAlpha() / 255f;

        bb.vertex(m, x, y + height, 0).color(r, g, b, a).texture(u0, v1);
        bb.vertex(m, x + width, y + height, 0).color(r, g, b, a).texture(u1, v1);
        bb.vertex(m, x + width, y, 0).color(r, g, b, a).texture(u1, v0);
        bb.vertex(m, x, y, 0).color(r, g, b, a).texture(u0, v0);

        Vector4f transformed = transformRect(stack, x, y, width, height);
        float scaleFactor = getScaleFactor();
        
        size.set(transformed.z, transformed.w);
        radius.set(topLeft * scaleFactor, topRight * scaleFactor, bottomRight * scaleFactor, bottomLeft * scaleFactor);

        draw(bb,texture);
    }
}

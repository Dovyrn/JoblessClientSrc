package dev.dov.jobless.client.render.shader.impl.core;

import dev.dov.jobless.client.render.shader.api.CoreShader;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector4f;

import java.awt.*;

public class RoundedOutlineRectShader extends CoreShader {

    Uniform size, radius, thickness;

    public RoundedOutlineRectShader() {
        super("rounded_outline_rect", VertexFormats.POSITION_COLOR);
    }

    @Override
    protected void initUniforms() {
        size = program.getUniform("u_size");
        radius = program.getUniform("u_radius");
        thickness = program.getUniform("u_thickness");
    }

    public void draw(MatrixStack stack,
                     float x,
                     float y,
                     float width,
                     float height,
                     float topLeft,
                     float topRight,
                     float bottomLeft,
                     float bottomRight,
                     float outlineThickness,
                     Color color) {
        draw(stack, x, y, width, height, topLeft, topRight, bottomLeft, bottomRight, outlineThickness, color, color, color, color);
    }

    public void draw(MatrixStack stack,
                     float x,
                     float y,
                     float width,
                     float height,
                     float topLeft,
                     float topRight,
                     float bottomLeft,
                     float bottomRight,
                     float outlineThickness,
                     Color color1,
                     Color color2,
                     Color color3,
                     Color color4) {
        if (program == null) load();

        BufferBuilder bb = beginBuffer();
        quadVertex(bb, stack, x, y, width, height, color1, color2, color3, color4);

        Vector4f transformed = transformRect(stack, x, y, width, height);
        float scaleFactor = getScaleFactor();
        
        size.set(transformed.z, transformed.w);
        radius.set(topLeft * scaleFactor, topRight * scaleFactor, bottomRight * scaleFactor, bottomLeft * scaleFactor);
        thickness.set(outlineThickness * scaleFactor);

        draw(bb);
    }

}
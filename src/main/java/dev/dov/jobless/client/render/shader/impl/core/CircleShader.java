package dev.dov.jobless.client.render.shader.impl.core;

import dev.dov.jobless.client.render.shader.api.CoreShader;
import lombok.Getter;
import net.minecraft.client.gl.Uniform;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector4f;

import java.awt.Color;

public class CircleShader extends CoreShader {

    @Getter
    private Uniform sizeUniform;
    @Getter
    private Uniform radiusUniform;
    
    public CircleShader() {
        super("circle", VertexFormats.POSITION_COLOR);
    }
    
    @Override
    protected void initUniforms() {
        sizeUniform = program.getUniform("u_size");
        radiusUniform = program.getUniform("u_radius");
    }
    
    public void draw(MatrixStack matrices, float centerX, float centerY, float radius, Color color) {
        draw(matrices,centerX,centerY,radius,color,color,color,color);
    }

    public void draw(MatrixStack matrices, float centerX, float centerY, float radius, Color color1,Color color2, Color color3, Color color4) {
        if (program == null) load();

        float circumference = radius * 2;
        float x = centerX - radius;
        float y = centerY - radius;


        BufferBuilder buffer = beginBuffer();

        quadVertex(buffer, matrices, x, y, circumference, circumference, color1,color2,color3,color4);

        Vector4f transformed = transformRect(matrices, x, y, circumference, circumference);
        float scaleFactor = getScaleFactor();
        float transformedRadius = radius * scaleFactor;
        
        sizeUniform.set(transformed.z, transformed.w);
        radiusUniform.set(transformedRadius);


        draw(buffer);
    }

}
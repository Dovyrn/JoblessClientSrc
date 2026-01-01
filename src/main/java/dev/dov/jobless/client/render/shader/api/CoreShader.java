package dev.dov.jobless.client.render.shader.api;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.util.Globals;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.*;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.awt.*;

@Getter
public abstract class  CoreShader implements Globals {
    @Setter
    protected ShaderProgram program;
    protected final String shaderName;
    protected final VertexFormat vertexFormat;
    
    protected CoreShader(String shaderName, VertexFormat vertexFormat) {
        this.shaderName = shaderName;
        this.vertexFormat = vertexFormat;
        Client.getInstance().getShaderManager().getShaders().add(this);
    }
    
    public void load() {
        Client.getInstance().getShaderManager().getShaders().forEach(e->{
            if (e.getProgram() == null){
                e.setProgram(mc.getShaderLoader().getOrCreateProgram(
                        new ShaderProgramKey(
                                Identifier.of(Client.MOD_ID,"core/"+e.getShaderName()),
                                e.getVertexFormat(),
                                Defines.EMPTY
                        )
                ));
                e.initUniforms();
            }
        });
    }
    
    protected abstract void initUniforms();
    


    protected void quadVertex(BufferBuilder bb,MatrixStack stack,float x, float y, float width, float height){
        Matrix4f a = stack.peek().getPositionMatrix();
        bb.vertex(a,x,y+height,0);
        bb.vertex(a,x+width,y+height,0);
        bb.vertex(a,x+width,y,0);
        bb.vertex(a,x,y,0);
    }

    protected void quadVertex(BufferBuilder bb, MatrixStack stack, float x, float y, float width, float height, Color color){
        Matrix4f m = stack.peek().getPositionMatrix();

        float r = color.getRed()/255f;
        float g = color.getGreen()/255f;
        float b = color.getBlue()/255f;
        float a = color.getAlpha()/255f;

        bb.vertex(m,x,y+height,0).color(r,g,b,a);
        bb.vertex(m,x+width,y+height,0).color(r,g,b,a);
        bb.vertex(m,x+width,y,0).color(r,g,b,a);
        bb.vertex(m,x,y,0).color(r,g,b,a);
    }

    protected void quadVertex(BufferBuilder bb, MatrixStack stack, float x, float y, float width, float height, Color topLeft, Color topRight, Color bottomLeft, Color bottomRight){
        Matrix4f m = stack.peek().getPositionMatrix();

        float tlR = topLeft.getRed()/255f;
        float tlG = topLeft.getGreen()/255f;
        float tlB = topLeft.getBlue()/255f;
        float tlA = topLeft.getAlpha()/255f;

        float trR = topRight.getRed()/255f;
        float trG = topRight.getGreen()/255f;
        float trB = topRight.getBlue()/255f;
        float trA = topRight.getAlpha()/255f;

        float blR = bottomLeft.getRed()/255f;
        float blG = bottomLeft.getGreen()/255f;
        float blB = bottomLeft.getBlue()/255f;
        float blA = bottomLeft.getAlpha()/255f;

        float brR = bottomRight.getRed()/255f;
        float brG = bottomRight.getGreen()/255f;
        float brB = bottomRight.getBlue()/255f;
        float brA = bottomRight.getAlpha()/255f;

            bb.vertex(m,x,y+height,0).color(blR,blG,blB,blA);
            bb.vertex(m,x+width,y+height,0).color(brR,brG,brB,brA);
            bb.vertex(m,x+width,y,0).color(trR,trG,trB,trA);
            bb.vertex(m,x,y,0).color(tlR,tlG,tlB,tlA);
    }

    protected void quadVertexUV(BufferBuilder bb, MatrixStack stack, float x, float y, float width, float height) {
        Matrix4f m = stack.peek().getPositionMatrix();
        bb.vertex(m, x, y + height, 0).texture(0f, 1f);
        bb.vertex(m, x + width, y + height, 0).texture(1f, 1f);
        bb.vertex(m, x + width, y, 0).texture(1f, 0f);
        bb.vertex(m, x, y, 0).texture(0f, 0f);
    }

    protected void draw(BufferBuilder bb){
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(program);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        BufferRenderer.drawWithGlobalProgram(bb.end());

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }


    protected void draw(BufferBuilder bb,int texture) {
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(program);
        RenderSystem.setShaderTexture(0,texture);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        BufferRenderer.drawWithGlobalProgram(bb.end());

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    public BufferBuilder beginBuffer(){
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,vertexFormat);
    }

    public float getScaleFactor(){
        return (float) mc.getWindow().getScaleFactor();
    }

    protected Vector4f transform(MatrixStack stack, float x, float y) {
        Matrix4f matrix = stack.peek().getPositionMatrix();
        Vector4f pos = new Vector4f(x, y, 0, 1);
        matrix.transform(pos);
        return pos;
    }

    protected Vector4f transformRect(MatrixStack stack, float x, float y, float width, float height) {
        Vector4f topLeft = transform(stack, x, y);
        Vector4f bottomRight = transform(stack, x + width, y + height);
        
        float scaleFactor = getScaleFactor();
        int windowHeight = mc.getWindow().getHeight();

        float screenX = topLeft.x * scaleFactor;
        float screenY;
        float screenHeight = (bottomRight.y - topLeft.y) * scaleFactor;
        if (net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC) {
            screenY = topLeft.y * scaleFactor;
        } else {
            screenY = windowHeight - (topLeft.y * scaleFactor) - screenHeight;
        }
        
        float screenWidth = (bottomRight.x - topLeft.x) * scaleFactor;

        return new Vector4f(screenX, screenY, screenWidth, screenHeight);
    }

    protected void drawFullScreen() {
        BufferBuilder bb = beginBuffer();
        quadVertexUV(bb, new MatrixStack(), 0, 0, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
        draw(bb);
    }
}
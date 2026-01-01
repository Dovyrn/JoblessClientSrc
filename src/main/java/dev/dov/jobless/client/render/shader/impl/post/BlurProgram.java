package dev.dov.jobless.client.render.shader.impl.post;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.util.Globals;
import net.minecraft.client.gl.*;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

// doesnt work
public class BlurProgram implements Globals {
    private SimpleFramebuffer input, output;
    private final ShaderProgram kawaseUp;
    private final ShaderProgram kawaseDown;
    private final Uniform downResolution;
    private final Uniform upResolution;
    private final Uniform downOffset;
    private final Uniform upOffset;

    public BlurProgram() {
        kawaseUp = mc.getShaderLoader().getOrCreateProgram(new ShaderProgramKey(
                Identifier.of(Client.MOD_ID, "core/kawase/up"),
                VertexFormats.POSITION_TEXTURE,
                Defines.EMPTY
        ));
        kawaseDown = mc.getShaderLoader().getOrCreateProgram(new ShaderProgramKey(
                Identifier.of(Client.MOD_ID, "core/kawase/down"),
                VertexFormats.POSITION_TEXTURE,
                Defines.EMPTY
        ));
        input = new SimpleFramebuffer(1, 1, false);
        output = new SimpleFramebuffer(1, 1, false);

        downResolution = kawaseDown.getUniform("Resolution");
        upResolution = kawaseUp.getUniform("Resolution");
        upOffset = kawaseUp.getUniform("Offset");
        downOffset = kawaseDown.getUniform("Offset");
    }

    public void draw(MatrixStack stack, int l) {
        int bw = mc.getFramebuffer().textureWidth;
        int bh = mc.getFramebuffer().textureHeight;

        RenderSystem.setShader(kawaseDown);
//        RenderSystem.disableBlend();
        for (int i = 0; i < l; i++) {
            int w = Math.max(1, bw >> i);
            int h = Math.max(1, bh >> i);

            output.resize(w, h);
            output.setTexFilter(GL11.GL_LINEAR);
            float offset = i + 0.5f;

            Framebuffer fbo = i == 0 ? mc.getFramebuffer() : input;
            renderToFbo(stack, w, h, offset, fbo, downResolution, downOffset);
        }

        RenderSystem.setShader(kawaseUp);
        RenderSystem.disableBlend();
        for (int i = (l - 1); i >= 0; i--) {
            int w = Math.max(1, bw >> i);
            int h = Math.max(1, bh >> i);

            output.resize(w, h);
            output.setTexFilter(GL11.GL_LINEAR);

            float offset = i + 0.5f;
            renderToFbo(stack, w, h, offset, input, upResolution, upOffset);
        }

        mc.getFramebuffer().beginWrite(true);
        RenderSystem.setShaderTexture(0, 0);
    }

    private void renderToFbo(MatrixStack stack, int w, int h, float offset, Framebuffer src, Uniform resolutionUniform, Uniform offsetUniform) {
        RenderSystem.setShaderTexture(0, src.getColorAttachment());

        resolutionUniform.set((float) w, (float) h);
        offsetUniform.set(offset);

        output.beginWrite(true);
        drawQuad(stack, 0, 0, w, h);
        output.endWrite();

        SimpleFramebuffer temp = input;
        input = output;
        output = temp;
    }

    public int getTexture() {
        return input.getColorAttachment();
    }

    private void drawQuad(MatrixStack stack, float x, float y, float width, float height) {
        BufferBuilder bb = RenderSystem.renderThreadTesselator().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        Matrix4f m = stack.peek().getPositionMatrix();
        bb.vertex(m, x, y + height, 0).texture(0f, 1f);
        bb.vertex(m, x + width, y + height, 0).texture(1f, 1f);
        bb.vertex(m, x + width, y, 0).texture(1f, 0f);
        bb.vertex(m, x, y, 0).texture(0f, 0f);
        BufferRenderer.drawWithGlobalProgram(bb.end());
    }
}
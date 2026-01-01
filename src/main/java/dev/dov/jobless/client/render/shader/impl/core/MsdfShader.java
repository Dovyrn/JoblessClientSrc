package dev.dov.jobless.client.render.shader.impl.core;

import dev.dov.jobless.client.render.shader.api.CoreShader;
import lombok.Getter;
import net.minecraft.client.gl.*;
import net.minecraft.client.render.VertexFormats;

@Getter
public class MsdfShader extends CoreShader {
    private Uniform pxRange;

    public MsdfShader() {
        super("msdf", VertexFormats.POSITION_TEXTURE_COLOR);
    }


    @Override
    protected void initUniforms() {
        pxRange = program.getUniform("pxRange");
    }
}
package dev.dov.jobless.client.render.shader.api;


import dev.dov.jobless.client.render.shader.impl.core.*;
import dev.dov.jobless.client.render.shader.impl.post.BlurProgram;

public interface GLShaders {

    interface Post {
        BlurProgram bp = new BlurProgram();
    }


    interface Core {
        CircleShader circle = new CircleShader();
        MsdfShader msdf = new MsdfShader();
        RoundedRectShader roundedRect = new RoundedRectShader();
        OutlineCircleShader outlineCircle = new OutlineCircleShader();
        RoundedOutlineRectShader roundedOutlineRect = new RoundedOutlineRectShader();
        RoundedImageShader roundedImage = new RoundedImageShader();
    }

}

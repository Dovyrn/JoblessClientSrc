#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 vertexCoord;
out vec4 vertexColor;
out vec2 texCoord0;

const vec2[4] rect = vec2[](
    vec2(1.0, 1.0),
    vec2(0.0, 1.0),
    vec2(0.0, 0.0),
    vec2(1.0, 0.0)
);

void main() {
    vertexCoord = rect[gl_VertexID%4];
    vertexColor = Color;
    texCoord0 = UV0;

    gl_Position = ProjMat * ModelViewMat * vec4(Position,1.0);
}
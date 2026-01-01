#version 330 core

layout(location = 0) in uvec2 packedData;
layout(location = 1) in vec3 chunkPos;

uniform vec3 worldPos;
uniform mat4 modelView;
uniform mat4 projection;

out vec4 vertexColor;

const vec3 vertices[4] = vec3[](
vec3(0.0, 0.0, 0.0),
vec3(0.0, 0.0, 1.0),
vec3(1.0, 0.0, 0.0),
vec3(1.0 ,0.0, 1.0)
);




void main() {
    uint color = packedData.x;
    uint data = packedData.y;

    float x = float((data >> 0u) & 0xFu);
    float y = float((data >> 4u) & 0xFu);
    float z = float((data >> 8u) & 0xFu);
    float w = float((data >> 12u) & 0xFu) + 1.0;
    float h = float((data >> 16u) & 0xFu) + 1.0;
    int dir = int((data >> 20u) & 0x7u);

    vec3 model = vertices[gl_VertexID % 4];

    if (dir == 0 || dir == 3 || dir == 5) {
        model.xyz = model.zyx;
    }

    model.x *= w;
    model.z *= h;

    if (dir == 0) {
    } else if (dir == 1) {
        model.y++;
    } else if (dir == 2) {
        model.xyz = model.yxz;
    } else if (dir == 3) {
        model.xyz = model.yxz;
        model.x++;
    } else if (dir == 4) {
        model.xyz = model.xzy;
    } else if (dir == 5) {
        model.xyz = model.xzy;
        model.z++;
    }



    float a = float((color >> 24u) & 0xFFu) / 255.0;
    float r = float((color >> 16u) & 0xFFu) / 255.0;
    float g = float((color >> 8u) & 0xFFu) / 255.0;
    float b = float(color & 0xFFu) / 255.0;

    vertexColor = vec4(r, g, b, a);
    gl_Position = projection * modelView * vec4(chunkPos + model + vec3(x,y,z), 1.0);
}

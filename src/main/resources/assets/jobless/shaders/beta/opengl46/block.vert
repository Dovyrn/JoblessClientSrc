#version 460 core

layout(location = 0) in uvec2 rawData;

layout(std430, binding = 0) readonly buffer ChunkPositions {
    vec4 chunkPositions[];
};

uniform mat4 mvp;

out vec4 vertexColor;

const vec3 vertices[4] = vec3[](
vec3(0.0, 0.0, 0.0),
vec3(0.0, 0.0, 1.0),
vec3(1.0, 0.0, 0.0),
vec3(1.0 ,0.0, 1.0)
);

void main() {
    int data = int(rawData.y);
    int color = int(rawData.x);
    float x = float((data >> 0) & 0xF);
    float y = float((data >> 4) & 0xF);
    float z = float((data >> 8) & 0xF);
    float w = float((data >> 12) & 0xF) + 1.0;
    float h = float((data >> 16) & 0xF) + 1.0;
    int dir = (data >> 20) & 0x7;

    vec3 model = vertices[gl_VertexID % 4];

    if (dir == 0 || dir == 3 || dir == 5) {
        model.xyz = model.zyx;
    }

    model.x *= w;
    model.z *= h;

    if (dir == 0){

    } else if (dir == 1){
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

    model += vec3(x, y, z);

    vec3 worldPos = model + chunkPositions[gl_DrawID].xyz;

    gl_Position = mvp * vec4(worldPos, 1.0);

    float a = float((color >> 24) & 0xFF) / 255.0;
    float r = float((color >> 16) & 0xFF) / 255.0;
    float g = float((color >> 8) & 0xFF) / 255.0;
    float b = float((color >> 0) & 0xFF) / 255.0;
    vertexColor = vec4(r, g, b, a);
}
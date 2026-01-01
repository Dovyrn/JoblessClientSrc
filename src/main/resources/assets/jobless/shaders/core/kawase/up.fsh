#version 150



in vec2 texCoord0;

uniform sampler2D Sampler0;
uniform vec2 Resolution;
uniform float Offset;

out vec4 fragColor;


void main() {
    vec2 uv = texCoord0;
    vec2 halfpixel = (1/Resolution) / 2.0;

    vec4 sum = texture(Sampler0, uv + vec2(-halfpixel.x * 2.0, 0.0) * Offset);
    sum += texture(Sampler0, uv + vec2(-halfpixel.x, halfpixel.y) * Offset) * 2.0;
    sum += texture(Sampler0, uv + vec2(0.0, halfpixel.y * 2.0) * Offset);
    sum += texture(Sampler0, uv + vec2(halfpixel.x, halfpixel.y) * Offset) * 2.0;
    sum += texture(Sampler0, uv + vec2(halfpixel.x * 2.0, 0.0) * Offset);
    sum += texture(Sampler0, uv + vec2(halfpixel.x, -halfpixel.y) * Offset) * 2.0;
    sum += texture(Sampler0, uv + vec2(0.0, -halfpixel.y * 2.0) * Offset);
    sum += texture(Sampler0, uv + vec2(-halfpixel.x, -halfpixel.y) * Offset) * 2.0;

    fragColor = sum / 12.0;
}
#version 150

uniform vec2 u_size;
uniform float u_radius;
uniform float u_thickness;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 vertexCoord;
out vec4 fragColor;

float sdfCircleOutline(vec2 p, float r, float thickness) {
    float dist = length(p) - r;
    return max(dist, -(dist + thickness));
}

void main() {
    vec2 center = u_size * 0.5;
    vec2 point = (vertexCoord * u_size) - center;
    float dist = sdfCircleOutline(point, u_radius, u_thickness);
    float edge = fwidth(dist);

    float alpha = smoothstep(edge, -edge, dist);

    if(alpha <= 0.01) discard;

    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha) * ColorModulator;
}

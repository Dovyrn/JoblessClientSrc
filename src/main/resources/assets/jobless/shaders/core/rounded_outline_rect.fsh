#version 150

uniform vec2 u_size;
uniform vec4 u_radius;
uniform float u_thickness;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 vertexCoord;
out vec4 fragColor;

float sdfRoundedOutline(in vec2 p, in vec2 b, in vec4 r, float thickness) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x  = (p.y > 0.0) ? r.x  : r.y;
    vec2 q = abs(p) - b + r.x;
    float d = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
    return max(d, -(d + thickness));
}

void main() {
    vec2 p = u_size*0.5;
    float dist = sdfRoundedOutline(p - (vertexCoord * u_size), p, u_radius, u_thickness);
    float edge = fwidth(dist);
    float alpha = smoothstep(edge, -edge, dist);
    if(alpha <= 0.01) discard;
    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha) * ColorModulator;
}

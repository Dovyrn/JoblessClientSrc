#version 150

uniform sampler2D Sampler0;
uniform vec2 u_size;
uniform vec4 u_radius;
uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;
in vec2 vertexCoord;
out vec4 fragColor;

float sdRoundedBox( in vec2 p, in vec2 b, in vec4 r )
{
    r.xy = (p.x>0.0)?r.xy : r.zw;
    r.x  = (p.y>0.0)?r.x  : r.y;
    vec2 q = abs(p)-b+r.x;
    return min(max(q.x,q.y),0.0) + length(max(q,0.0)) - r.x;
}

void main() {
    vec2 p = u_size*0.5;
    float dist = sdRoundedBox(p - (vertexCoord * u_size), p, u_radius);
    float edge = fwidth(dist);
    float alpha = smoothstep(edge, -edge, dist);
    if (alpha <= 0.01) discard;
    
    vec4 texColor = texture(Sampler0, texCoord0);
    fragColor = vec4(texColor.rgb,texColor.a*alpha)*ColorModulator*vertexColor;
}

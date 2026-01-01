#version 150

uniform vec2 u_size;
uniform float u_radius;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 vertexCoord;
out vec4 fragColor;

float sdfCircle(vec2 p, float r){
  return length(p)-r;
}

void main(){
    vec2 center = u_size * 0.5;
    vec2 point = (vertexCoord * u_size) - center;
    float dist = sdfCircle(point, u_radius);

    float edge = fwidth(dist);
    float alpha = smoothstep(edge,-edge,dist);

    fragColor = vec4(vertexColor.rgb,vertexColor.a*alpha)*ColorModulator;
}

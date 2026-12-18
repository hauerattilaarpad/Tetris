#version 460 core

layout(location = 0) in vec4 iRect;
layout(location = 1) in vec4 iColor;
layout(location = 2) in vec4 iUv;
layout(location = 3) in vec4 iParams;

uniform vec4 uView;

out vec2 vLocal;
out vec2 vUv;
out vec4 vColor;
flat out vec4 vParams;
flat out vec2 vSize;

void main() {
    vec2 corner = vec2(gl_VertexID & 1, (gl_VertexID >> 1) & 1);

    vec2 world = iRect.xy + corner * iRect.zw;

    gl_Position = vec4(world * uView.xy + uView.zw, 0.0, 1.0);
    vLocal = corner;
    vUv = mix(iUv.xy, iUv.zw, corner);
    vColor = iColor;
    vParams = iParams;
    vSize = iRect.zw;
}

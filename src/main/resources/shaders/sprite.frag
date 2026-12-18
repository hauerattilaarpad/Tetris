#version 460 core

in vec2 vLocal;
in vec2 vUv;
in vec4 vColor;
flat in vec4 vParams;
flat in vec2 vSize;

layout(binding = 0) uniform sampler2D uAtlas;

out vec4 fragColor;

const int SOLID = 0;
const int BLOCK = 1;
const int GLYPH = 2;
const int PARTICLE = 3;

const float BLOCK_RADIUS = 4.0;
const float BLOCK_GAP = 1.0;
const float BLOCK_EDGE = 5.0;
const float BLOCK_EDGE_SHADE = 0.6;
const float DISSOLVE_SHRINK = 0.8;
const float DISSOLVE_GLOW = 3.0;
const float OUTLINE_FILL = 0.1;
const float ALPHA_CUTOFF = 0.002;
const float EXPOSURE = 1.5;

float roundBox(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - halfSize + radius;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
}

void main() {
    int style = int(vParams.x + 0.5);
    vec2 p = (vLocal - 0.5) * vSize;
    float aa = length(fwidth(p)) / sqrt(2.0);
    vec4 color = vColor;

    if (style == SOLID) {
        float d = roundBox(p, vSize * 0.5, vParams.y);
        color.a *= 1.0 - smoothstep(-aa, 0.0, d);

    } else if (style == BLOCK) {
        float dissolve = vParams.z;
        vec2 halfSize = vSize * 0.5 * (1.0 - dissolve * DISSOLVE_SHRINK) - BLOCK_GAP;
        float d = roundBox(p, halfSize, BLOCK_RADIUS);
        float mask = 1.0 - smoothstep(-aa, aa, d);
        float edge = clamp(-d / BLOCK_EDGE, 0.0, 1.0);
        vec3 c = vColor.rgb * mix(BLOCK_EDGE_SHADE, 1.0, edge);
        c = mix(c, vec3(DISSOLVE_GLOW), dissolve);
        color = vec4(c, vColor.a * mask * (1.0 - dissolve));

    } else if (style == GLYPH) {
        color.a *= texture(uAtlas, vUv).r;

    } else if (style == PARTICLE) {
        float r = length(vLocal - 0.5) * 2.0;
        float falloff = max(1.0 - r, 0.0);
        color.a *= falloff * falloff;

    } else {
        float d = roundBox(p, vSize * 0.5 - BLOCK_GAP, vParams.y);
        float inside = 1.0 - smoothstep(-aa, 0.0, d);
        float ring = smoothstep(-vParams.z - aa, -vParams.z, d) * inside;
        color.a *= max(ring, inside * OUTLINE_FILL);
    }

    if (color.a < ALPHA_CUTOFF) {
        discard;
    }
    color.rgb = vec3(1.0) - exp(-color.rgb * EXPOSURE);
    fragColor = color;
}

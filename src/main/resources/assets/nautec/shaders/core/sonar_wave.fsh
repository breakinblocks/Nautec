#version 330
#extension GL_ARB_separate_shader_objects : require

// Adapted from Scannable Reforged 1.0.1 (MIT); see LICENSE-SCANNABLE.
// Fullscreen scan-reveal effect. Reconstructs world position from the main depth buffer and
// paints an additive expanding spherical shell ("ping wave") onto whatever surface it crosses.
// Ported from the 1.21.1 ShaderInstance shader to the 1.21.6 RenderPipeline/UBO convention.

uniform sampler2D DepthSampler;

// Bound from the active world projection (RenderSystem.getProjectionMatrixBuffer()).
layout(std140) uniform Projection {
    mat4 ProjMat;
};

// Per-frame parameters (see SonarPulseRenderer).
layout(std140) uniform ScanInfo {
    mat4 InvViewMat;  // inverse of the camera view-rotation matrix
    vec4 Center;      // xyz = scan centre relative to camera (subtract in double precision)
    vec4 Params;      // x = current wave radius, y = band width
};

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

float ndcDepth(float depth) {
#ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
    return depth;
#else
    return depth * 2.0 - 1.0;
#endif
}

const float sharpness = 10.0;
const vec4 outerColor = vec4(0.8, 1.0, 0.9, 1.0);
const vec4 midColor = vec4(0.4, 0.5, 0.7, 1.0);
const vec4 innerColor = vec4(0.1, 0.4, 0.9, 1.0);
const vec4 scanlineColor = vec4(0.6, 1.0, 0.2, 1.0);

float scanlines() {
    return sin(gl_FragCoord.y) * 0.5 + 0.5;
}

vec3 worldpos(float depth) {
    float z = ndcDepth(depth);
    vec4 clipSpacePosition = vec4(texCoord * 2.0 - 1.0, z, 1.0);
    vec4 viewSpacePosition = inverse(ProjMat) * clipSpacePosition;
    viewSpacePosition /= viewSpacePosition.w;
    vec4 worldSpacePosition = InvViewMat * viewSpacePosition;
    return worldSpacePosition.xyz;
}

void main() {
    vec4 color = vec4(0.0);

    float depth = texture(DepthSampler, texCoord).r;
    vec3 pos = worldpos(depth);
    float dist = distance(pos, Center.xyz);
    float radius = Params.x;
    float width = Params.y;

    if (dist < radius && dist > radius - width && depth > 0.0) {
        float diff = 1.0 - (radius - dist) / width;
        vec4 edge = mix(midColor, outerColor, pow(diff, sharpness));
        color = mix(innerColor, edge, diff) + scanlines() * scanlineColor;
        color *= diff;
    }

    fragColor = color;
}

#version 300 es
precision highp float;

out vec4 fragmentColor;
in vec4 texCoord;
in vec4 worldNormal;
in vec4 worldTangent;
in vec4 worldPosition;

uniform struct{
    mat4 viewProjMatrix;
    vec3 position;
} camera;

uniform struct{
    sampler2D diffuseTexture;
} material;

void main() {
    vec4 clip = worldPosition * camera.viewProjMatrix;
    vec3 ndc  = clip.xyz / max(clip.w, 1e-6);
    vec2 uv   = ndc.xy * 0.5 + 0.5;

    uv.y = 1.0 - uv.y;

    fragmentColor = vec4(texture(material.diffuseTexture, uv).rgb, 1.0);
}

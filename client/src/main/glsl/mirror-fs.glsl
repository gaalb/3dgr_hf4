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

float hash12(vec2 p){
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

void main() {
    vec4 clip = worldPosition * camera.viewProjMatrix;
    vec3 ndc  = clip.xyz / max(clip.w, 1e-6);
    vec2 uv   = ndc.xy * 0.5 + 0.5;
    uv.y = 1.0 - uv.y;

    vec2 texSize = vec2(textureSize(material.diffuseTexture, 0));
    vec2 texel   = 1.0 / texSize;

    float n1 = hash12(gl_FragCoord.xy * 0.123);
    float n2 = hash12(gl_FragCoord.yx * 0.456);

    const float AMOUNT_TEXELS = 3.0;
    vec2 jitter = (vec2(n1, n2) - 0.5) * (AMOUNT_TEXELS) * texel;

    vec3 col = texture(material.diffuseTexture, uv + jitter).rgb;
    fragmentColor = vec4(col, 1.0);
}

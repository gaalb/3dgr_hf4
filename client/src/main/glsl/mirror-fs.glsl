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
    vec3 kd;
    vec3 ks;
    float shininess;
    sampler2D diffuseTexture;
} material;

void main(void) {
    fragmentColor = vec4(texture(material.diffuseTexture, texCoord.xy).rgb, 1.0);
}

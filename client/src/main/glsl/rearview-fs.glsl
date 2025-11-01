#version 300 es
precision highp float;

out vec4 fragmentColor;
in vec4 texCoord;
in vec4 worldNormal;
in vec4 worldTangent;
in vec4 worldPosition;

uniform struct{
    sampler2D diffuseTexture;
} material;

void main(void) {
    fragmentColor = texture(material.diffuseTexture, vec2(1.0 - texCoord.x, 1.0 - texCoord.y));
}

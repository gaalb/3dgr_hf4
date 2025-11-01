#version 300 es
layout(location = 0) in vec4 vertexPosition;
layout(location = 1) in vec4 vertexNormal;
layout(location = 2) in vec4 vertexTangent;
layout(location = 3) in vec4 vertexBitangent;
layout(location = 4) in vec4 vertexTexCoord;
out vec4 texCoord; // passed to FS
out vec4 worldPosition;
out vec4 worldNormal;
out vec4 worldTangent;
out vec4 worldBitangent;

uniform struct{
  mat4 modelMatrix;
  mat4 modelMatrixInverse;
} gameObject;

uniform struct{
  mat4 viewProjMatrix;
  vec3 position;
} camera;

void main(void) {
  worldPosition = vertexPosition * gameObject.modelMatrix;
  gl_Position =  worldPosition * camera.viewProjMatrix;

  worldNormal = gameObject.modelMatrixInverse * vec4(vertexNormal.xyz, 0);
  worldTangent = vec4(vertexTangent.xyz, 0) * gameObject.modelMatrix;
  worldBitangent = vec4(vertexBitangent.xyz, 0) * gameObject.modelMatrix;
  texCoord = vertexTexCoord;
}

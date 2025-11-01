#version 300 es
in vec4 vertexPosition;
in vec4 vertexTexCoord;
out vec4 texCoord;
out vec4 rayDir;

uniform struct {
  mat4 rayDirMatrix;
} camera;

void main(void) {
  texCoord = vertexTexCoord;
  gl_Position = vertexPosition;
  rayDir = vertexPosition * camera.rayDirMatrix;
}

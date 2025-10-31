#version 300 es
precision highp float;

out vec4 fragmentColor;
in vec4 tex;
in vec4 worldNormal;
in vec4 worldPosition;

uniform struct{
  sampler2D colorTexture;
} material;

uniform struct{
  mat4 viewProjMatrix;
  vec3 position;
} camera;

uniform struct{
  vec4 position;
  vec3 powerDensity;
} lights[8];

vec3 shade(vec3 normal, vec3 lightDir, vec3 powerDensity, vec3 materialColor) {
  vec3 N = normalize(normal);
  vec3 L = normalize(-lightDir);
  float ndotl = max(dot(N, L), 0.0);
  return powerDensity * materialColor * ndotl;
}

void main(void) {
  vec3 base = texture(material.colorTexture, tex.xy / max(tex.w, 1.0)).rgb;
  vec3 N    = normalize(worldNormal.xyz);
  vec3 x    = worldPosition.xyz / max(worldPosition.w, 1e-6);
  vec3 rgb = vec3(0.0);

  for (int i = 0; i < 2; ++i) {
    vec3 L = (lights[i].position.w == 0.0)
             ? -normalize(lights[i].position.xyz)
             : normalize(lights[i].position.xyz - x);
    rgb += shade(N, L, lights[i].powerDensity, base);
  }

  fragmentColor = vec4(rgb, 1.0);
}

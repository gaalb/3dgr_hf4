#version 300 es
precision highp float;

out vec4 fragmentColor;
in vec4 texCoord;
in vec4 worldPosition;
in vec4 worldNormal;
in vec4 worldTangent;
in vec4 worldBitangent;


uniform struct{
    mat4 viewProjMatrix;
    vec3 position;
} camera;

uniform struct {
    vec3 position;
    vec3 direction;
    vec3 powerDensity;
    vec3 ambient;
} lights[8];

uniform struct{
    vec3 kd;
    vec3 ks;
    float shininess;
    sampler2D diffuseTexture;
    sampler2D normalTexture;
} material;

vec3 brdf(vec3 normal, vec3 lightDir, vec3 viewDir) {
    vec3 albedo = texture(material.diffuseTexture, texCoord.xy).rgb;
    return material.kd * albedo;
}

vec3 shade(vec3 powerDensity, vec3 normal, vec3 lightDir, vec3 viewDir) {
    float cosa = clamp(dot(lightDir, normal), 0.0, 1.0);
    vec3 diffuse = powerDensity * cosa * brdf(normal, lightDir, viewDir);

    vec3 halfway = normalize(lightDir + viewDir);
    float cosdelta = clamp(dot(normal, halfway), 0.0, 1.0);
    float costthetaLight = clamp(dot(lightDir, halfway), 0.0, 1.0); // cos(theta')
    float costthetaView = clamp(dot(viewDir, halfway), 0.0, 1.0); // cos(theta)
    float maxBlinnCorr = costthetaLight / max(costthetaLight, costthetaView);
    vec3 specular = powerDensity * pow(cosdelta, material.shininess) * material.ks * maxBlinnCorr;
    return diffuse + specular;
}

void main(void) {
    vec3 T = normalize(worldTangent.xyz);
    vec3 B = normalize(worldBitangent.xyz);
    vec3 N = normalize(worldNormal.xyz);
    mat3 TBN = mat3(T, B, N);
    vec3 n_ts = texture(material.normalTexture, texCoord.xy).xyz * 2.0 - 1.0;
    vec3 n_ws = normalize(TBN * n_ts);

    vec3 x = worldPosition.xyz / worldPosition.w;
    vec3 viewDir = normalize(camera.position - x);

    vec3 radianceToEye = vec3(0.0);
    for (int i=0; i<2; ++i) {
        radianceToEye += lights[i].ambient * texture(material.diffuseTexture, texCoord.xy).rgb;
        vec3 lightDiff = lights[i].position - x;
        float d2 = dot(lightDiff, lightDiff);
        vec3 lightDir = lightDiff / sqrt(d2);
        float dirFactor = pow(max(dot(-normalize(lights[i].direction), lightDir), 0.0), 3.0);
        vec3 powerDensity = lights[i].powerDensity / d2 * dirFactor;
        radianceToEye += shade(powerDensity, n_ws, lightDir, viewDir);
    }
    fragmentColor = vec4(radianceToEye, 1.0);
}

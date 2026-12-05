#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float MaterialHighlights;

in vec2 texCoord;
in vec4 shadedColor;
in vec4 surfaceTint;
in vec4 lightMap;
in vec4 overlay;
in vec3 viewNormal;
in vec3 viewPosition;
in vec3 viewLight0;
in vec3 viewLight1;
in float vertexDistance;
out vec4 fragColor;

vec3 safeNormal(vec3 v) { return v * inversesqrt(max(dot(v, v), 0.0000001)); }

// Original bounded microfacet response. It uses Minecraft's lights, not an HDR
// environment map: no screen-space reflections or shader-pack dependency.
vec3 reflection(vec3 n, vec3 v, vec3 l, vec3 f0, float roughness) {
    vec3 h = safeNormal(v + l);
    float nv = max(dot(n, v), 0.02);
    float nl = max(dot(n, l), 0.0);
    float nh = max(dot(n, h), 0.0);
    float vh = max(dot(v, h), 0.0);
    float a = roughness * roughness;
    float a2 = a * a;
    float denominator = nh * nh * (a2 - 1.0) + 1.0;
    float distribution = a2 / max(3.14159265 * denominator * denominator, 0.00001);
    float k = (roughness + 1.0) * (roughness + 1.0) * 0.125;
    float geometry = nv / (nv * (1.0 - k) + k) * nl / (nl * (1.0 - k) + k);
    vec3 fresnel = f0 + (vec3(1.0) - f0) * pow(1.0 - vh, 5.0);
    return distribution * geometry * fresnel * nl / max(4.0 * nv * nl, 0.001);
}

void main() {
    vec4 sampleColor = texture(Sampler0, texCoord);
    if (sampleColor.a < 0.1) discard;
    vec3 material = sampleColor.rgb * surfaceTint.rgb * ColorModulator.rgb;
    vec3 color = sampleColor.rgb * shadedColor.rgb * ColorModulator.rgb * lightMap.rgb;
    // Only the dedicated *_surface textures encode roughness in alpha. All
    // ordinary RGB materials are matte; output opacity is never this marker.
    float surface = sampleColor.a < 0.998 ? 1.0 : 0.0;
    float metallic = sampleColor.a >= 0.7 ? 1.0 : 0.0;
    float roughness = clamp((sampleColor.a - (metallic > 0.5 ? 0.8 : 0.4)) / 0.19, 0.12, 0.98);
    float illumination = max(lightMap.r, max(lightMap.g, lightMap.b));
    if (surface > 0.5 && MaterialHighlights > 0.001 && illumination > 0.001) {
        vec3 n = safeNormal(viewNormal);
        vec3 v = safeNormal(-viewPosition);
        if (dot(n, v) < 0.0) n = -n;
        vec3 f0 = mix(vec3(0.04), clamp(material * 1.25, 0.0, 0.98), metallic);
        vec3 specular = reflection(n, v, safeNormal(viewLight0), f0, roughness)
                      + reflection(n, v, safeNormal(viewLight1), f0, roughness);
        specular = specular / (vec3(1.0) + specular);
        color += MaterialHighlights * illumination * 0.36 * specular;
    }
    color = mix(overlay.rgb, color, overlay.a);
    fragColor = linear_fog(vec4(color, surfaceTint.a * ColorModulator.a), vertexDistance, FogStart, FogEnd, FogColor);
}

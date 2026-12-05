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

void main() {
    vec4 sampleColor = texture(Sampler0, texCoord);
    vec3 n = safeNormal(viewNormal);
    vec3 v = safeNormal(-viewPosition);
    if (dot(n, v) < 0.0) n = -n;
    float fresnel = pow(1.0 - clamp(dot(n, v), 0.0, 1.0), 5.0);
    float highlight = pow(max(dot(n, safeNormal(v + safeNormal(viewLight0))), 0.0), 96.0)
                    + pow(max(dot(n, safeNormal(v + safeNormal(viewLight1))), 0.0), 96.0);
    float illumination = max(lightMap.r, max(lightMap.g, lightMap.b));
    vec3 color = sampleColor.rgb * shadedColor.rgb * ColorModulator.rgb * lightMap.rgb;
    color += (0.18 * fresnel + 0.38 * highlight) * illumination * MaterialHighlights;
    color = mix(overlay.rgb, color, overlay.a);
    float opacity = sampleColor.a * mix(0.68, 0.98, fresnel) * surfaceTint.a * ColorModulator.a;
    fragColor = linear_fog(vec4(color, opacity), vertexDistance, FogStart, FogEnd, FogColor);
}

#version 150

#moj_import <fog.glsl>
#moj_import <light.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

out vec2 texCoord;
out vec4 shadedColor;
out vec4 surfaceTint;
out vec4 lightMap;
out vec4 overlay;
out vec3 viewNormal;
out vec3 viewPosition;
out vec3 viewLight0;
out vec3 viewLight1;
out float vertexDistance;

void main() {
    vec4 position = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * position;
    viewPosition = position.xyz;
    viewNormal = mat3(ModelViewMat) * Normal;
    viewLight0 = mat3(ModelViewMat) * Light0_Direction;
    viewLight1 = mat3(ModelViewMat) * Light1_Direction;
    texCoord = UV0;
    shadedColor = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
    surfaceTint = Color;
    lightMap = texelFetch(Sampler2, UV2 / 16, 0);
    overlay = texelFetch(Sampler1, UV1, 0);
    vertexDistance = fog_distance(position.xyz, FogShape);
}

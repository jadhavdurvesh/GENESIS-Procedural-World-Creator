#version 460 core

in float vHeight;
in vec3 vNormal;
in vec3 vFragPos;

uniform vec3 uSunDir;

out vec4 FragColor;

vec3 biomeColor(float h) {
    if (h < 0.36) return vec3(0.12, 0.37, 0.62); // Ocean
    if (h < 0.42) return vec3(0.85, 0.76, 0.55); // Beach
    if (h < 0.62) return vec3(0.28, 0.54, 0.27); // Grass
    if (h < 0.78) return vec3(0.45, 0.41, 0.36); // Mountain
    return vec3(0.95, 0.97, 0.99);               // Snow
}

void main() {
    vec3 norm = normalize(vNormal);
    float diff = max(dot(norm, normalize(uSunDir)), 0.0);
    vec3 base = biomeColor(vHeight);
    vec3 lit = base * (0.3 + 0.7 * diff);
    FragColor = vec4(lit, 1.0);
}

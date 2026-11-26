#version 460 core

in vec3 vFragPos;

uniform float uTime;

out vec4 FragColor;

void main() {
    float ripple = 0.04 * sin(vFragPos.x * 0.25 + uTime * 2.0) * cos(vFragPos.z * 0.25 - uTime * 1.5);
    vec3 waterColor = vec3(0.10, 0.36, 0.64) + vec3(ripple);
    FragColor = vec4(waterColor, 0.78);
}

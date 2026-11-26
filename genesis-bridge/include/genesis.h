#ifndef GENESIS_H
#define GENESIS_H

#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

/**
 * Returns a null-terminated version string allocated by genesis-core.
 * Must be released using genesis_free_string().
 */
const char* genesis_version(void);

/**
 * Frees a version string returned by genesis_version().
 */
void genesis_free_string(const char* ptr);

/**
 * Generates a 2D normalized heightmap in [0.0, 1.0] into caller-provided buffer.
 * Returns 0 on success, negative error code on failure.
 */
int32_t genesis_generate_heightmap(
    uint64_t seed,
    uint32_t width,
    uint32_t height,
    double scale,
    uint32_t octaves,
    double persistence,
    double lacunarity,
    float* buffer
);

/**
 * Applies hydraulic erosion to an existing heightmap buffer in place.
 * Returns 0 on success, negative error code on failure.
 */
int32_t genesis_apply_erosion(
    float* heightmap,
    uint32_t width,
    uint32_t height,
    uint32_t iterations
);

/**
 * Classifies a terrain cell into a biome ID (0..7).
 */
int32_t genesis_classify_biome(
    float height,
    float moisture,
    float temperature
);

/* C bridge memory & indexing helpers */
int32_t genesis_heightmap_index(int32_t width, int32_t x, int32_t y);
float* genesis_buffer_alloc(int32_t width, int32_t height);
void genesis_buffer_free(float* buffer);

#ifdef __cplusplus
}
#endif

#endif /* GENESIS_H */

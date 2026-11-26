#include "genesis.h"

#include <stddef.h>
#include <stdlib.h>

int32_t genesis_heightmap_index(int32_t width, int32_t x, int32_t y) {
    if (width <= 0 || x < 0 || y < 0) {
        return -1;
    }
    return y * width + x;
}

float* genesis_buffer_alloc(int32_t width, int32_t height) {
    if (width <= 0 || height <= 0) {
        return NULL;
    }
    size_t count = (size_t)width * (size_t)height;
    return (float*)calloc(count, sizeof(float));
}

void genesis_buffer_free(float* buffer) {
    free(buffer);
}

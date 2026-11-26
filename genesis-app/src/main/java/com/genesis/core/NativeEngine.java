package com.genesis.core;

import com.sun.jna.Library;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;

/**
 * JNA Foreign Function Interface bindings to the Rust {@code genesis_core} native library.
 * Falls back to a pure-Java procedural wave generator when the native library is unavailable.
 */
public class NativeEngine {

    private interface GenesisCore extends Library {
        Pointer genesis_version();

        void genesis_free_string(Pointer ptr);

        int genesis_generate_heightmap(
            long seed,
            int width,
            int height,
            double scale,
            int octaves,
            double persistence,
            double lacunarity,
            Pointer buffer
        );

        int genesis_apply_erosion(
            Pointer heightmap,
            int width,
            int height,
            int iterations
        );

        int genesis_classify_biome(
            float height,
            float moisture,
            float temperature
        );
    }

    private final GenesisCore nativeLib;
    private final boolean nativeLoaded;

    public NativeEngine() {
        this(true);
    }

    /**
     * Package-private constructor allowing tests to force fallback mode.
     */
    NativeEngine(boolean tryLoadNative) {
        GenesisCore loaded = null;
        boolean success = false;
        if (tryLoadNative) {
            try {
                loaded = Native.load("genesis_core", GenesisCore.class);
                success = true;
            } catch (UnsatisfiedLinkError | RuntimeException ignored) {
                loaded = null;
                success = false;
            }
        }
        this.nativeLib = loaded;
        this.nativeLoaded = success;
    }

    public boolean isNativeLoaded() {
        return nativeLoaded;
    }

    public String getVersion() {
        if (!nativeLoaded || nativeLib == null) {
            return "0.1.0-fallback";
        }
        Pointer ptr = nativeLib.genesis_version();
        if (ptr == null) {
            return "unknown";
        }
        try {
            return ptr.getString(0, "UTF-8");
        } finally {
            nativeLib.genesis_free_string(ptr);
        }
    }

    public float[] generateHeightmap(
        long seed,
        int width,
        int height,
        double scale,
        int octaves,
        double persistence,
        double lacunarity
    ) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be positive");
        }

        if (!nativeLoaded || nativeLib == null) {
            return generateFallbackHeightmap(seed, width, height, scale);
        }

        int count = width * height;
        try (Memory buffer = new Memory((long) count * Float.BYTES)) {
            int rc = nativeLib.genesis_generate_heightmap(
                seed, width, height, scale, octaves, persistence, lacunarity, buffer
            );
            if (rc != 0) {
                throw new IllegalStateException("genesis_generate_heightmap failed with code: " + rc);
            }
            return buffer.getFloatArray(0, count);
        }
    }

    public void applyErosion(float[] heightmap, int width, int height, int iterations) {
        if (heightmap == null || heightmap.length < width * height) {
            throw new IllegalArgumentException("Invalid heightmap buffer");
        }
        if (!nativeLoaded || nativeLib == null) {
            return;
        }

        int count = width * height;
        try (Memory buffer = new Memory((long) count * Float.BYTES)) {
            buffer.write(0, heightmap, 0, count);
            int rc = nativeLib.genesis_apply_erosion(buffer, width, height, iterations);
            if (rc != 0) {
                throw new IllegalStateException("genesis_apply_erosion failed with code: " + rc);
            }
            float[] updated = buffer.getFloatArray(0, count);
            System.arraycopy(updated, 0, heightmap, 0, count);
        }
    }

    public int classifyBiome(float height, float moisture, float temperature) {
        if (!nativeLoaded || nativeLib == null) {
            if (height < 0.22f) return 0;
            if (height < 0.36f) return 1;
            if (height < 0.41f) return 2;
            if (height > 0.85f) return 7;
            if (height > 0.72f) return 6;
            if (height > 0.60f) return 5;
            return moisture > 0.52f ? 4 : 3;
        }
        return nativeLib.genesis_classify_biome(height, moisture, temperature);
    }

    private float[] generateFallbackHeightmap(long seed, int width, int height, double scale) {
        float[] result = new float[width * height];
        double phase = (seed % 1000) * 0.13;
        double freq = Math.max(scale, 0.001) * 2.5;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double n1 = Math.sin(x * freq + phase) * Math.cos(y * freq - phase);
                double n2 = 0.5 * Math.sin((x + y) * freq * 1.9 + phase * 0.7);
                double normalized = (n1 + n2) / 3.0 + 0.5;
                result[y * width + x] = (float) Math.max(0.0, Math.min(1.0, normalized));
            }
        }
        return result;
    }
}

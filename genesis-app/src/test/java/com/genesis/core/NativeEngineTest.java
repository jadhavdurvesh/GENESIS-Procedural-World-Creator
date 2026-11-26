package com.genesis.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeEngineTest {

    @Test
    void fallbackHeightmapHasExpectedSizeAndNormalizedValues() {
        NativeEngine engine = new NativeEngine(false);
        assertFalse(engine.isNativeLoaded());

        int width = 32;
        int height = 24;
        float[] map = engine.generateHeightmap(42L, width, height, 0.02, 4, 0.5, 2.0);

        assertNotNull(map);
        assertEquals(width * height, map.length);
        for (float v : map) {
            assertTrue(v >= 0.0f && v <= 1.0f, "Value out of range: " + v);
        }
    }

    @Test
    void activeEngineGeneratesValidHeightmap() {
        NativeEngine engine = new NativeEngine();
        float[] map = engine.generateHeightmap(123L, 16, 16, 0.03, 5, 0.5, 2.0);

        assertEquals(256, map.length);
        assertNotNull(engine.getVersion());
        for (float v : map) {
            assertTrue(v >= 0.0f && v <= 1.0f, "Value out of range: " + v);
        }
    }
}

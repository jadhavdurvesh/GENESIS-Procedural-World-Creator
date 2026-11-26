package com.genesis.renderer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CameraTest {

    @Test
    void defaultCameraValuesMatchConstants() {
        Camera camera = new Camera();
        assertEquals(Camera.DEFAULT_ANGLE_X, camera.getAngleX(), 1e-6);
        assertEquals(Camera.DEFAULT_ANGLE_Y, camera.getAngleY(), 1e-6);
        assertEquals(Camera.DEFAULT_DISTANCE, camera.getDistance(), 1e-6);
        assertEquals(0.0, camera.getPivotX(), 1e-6);
        assertEquals(0.0, camera.getPivotZ(), 1e-6);
    }

    @Test
    void zoomClampsWithinBoundsAndResetRestoresDefaults() {
        Camera camera = new Camera();

        camera.zoomBy(-10000.0);
        assertEquals(Camera.MIN_DISTANCE, camera.getDistance(), 1e-6);

        camera.zoomBy(10000.0);
        assertEquals(Camera.MAX_DISTANCE, camera.getDistance(), 1e-6);

        camera.orbitBy(25.0, -10.0);
        camera.panBy(15.0, -20.0);
        assertTrue(camera.getPivotX() != 0.0);

        camera.reset();
        assertEquals(Camera.DEFAULT_ANGLE_X, camera.getAngleX(), 1e-6);
        assertEquals(Camera.DEFAULT_ANGLE_Y, camera.getAngleY(), 1e-6);
        assertEquals(Camera.DEFAULT_DISTANCE, camera.getDistance(), 1e-6);
        assertEquals(0.0, camera.getPivotX(), 1e-6);
        assertEquals(0.0, camera.getPivotZ(), 1e-6);
    }
}

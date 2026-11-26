package com.genesis.renderer;

import javafx.scene.PerspectiveCamera;
import javafx.scene.SubScene;
import javafx.scene.input.MouseButton;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

/**
 * Orbit camera controller wrapping a JavaFX {@link PerspectiveCamera}.
 */
public class Camera {

    public static final double DEFAULT_ANGLE_X = -35.0;
    public static final double DEFAULT_ANGLE_Y = 45.0;
    public static final double DEFAULT_DISTANCE = 320.0;
    public static final double MIN_DISTANCE = 40.0;
    public static final double MAX_DISTANCE = 1500.0;

    private double angleX = DEFAULT_ANGLE_X;
    private double angleY = DEFAULT_ANGLE_Y;
    private double distance = DEFAULT_DISTANCE;
    private double pivotX = 0.0;
    private double pivotY = 0.0;
    private double pivotZ = 0.0;

    private double lastMouseX;
    private double lastMouseY;

    private PerspectiveCamera fxCamera;
    private Rotate rotateX;
    private Rotate rotateY;
    private Translate pivotTranslate;
    private Translate zoomTranslate;

    public PerspectiveCamera getFxCamera() {
        if (fxCamera == null) {
            fxCamera = new PerspectiveCamera(true);
            fxCamera.setNearClip(0.5);
            fxCamera.setFarClip(5000.0);
            fxCamera.setFieldOfView(45.0);

            pivotTranslate = new Translate(pivotX, pivotY, pivotZ);
            rotateY = new Rotate(angleY, Rotate.Y_AXIS);
            rotateX = new Rotate(angleX, Rotate.X_AXIS);
            zoomTranslate = new Translate(0, 0, -distance);

            fxCamera.getTransforms().addAll(pivotTranslate, rotateY, rotateX, zoomTranslate);
        }
        return fxCamera;
    }

    public void attachTo(SubScene scene) {
        scene.setCamera(getFxCamera());

        scene.setOnMousePressed(event -> {
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
        });

        scene.setOnMouseDragged(event -> {
            double dx = event.getSceneX() - lastMouseX;
            double dy = event.getSceneY() - lastMouseY;
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();

            if (event.getButton() == MouseButton.PRIMARY) {
                orbitBy(dx * 0.35, -dy * 0.35);
            } else if (event.getButton() == MouseButton.SECONDARY) {
                panBy(-dx * 0.3, -dy * 0.3);
            }
        });

        scene.setOnScroll(event -> zoomBy(-event.getDeltaY() * 0.5));
    }

    public void orbitBy(double deltaYaw, double deltaPitch) {
        angleY = (angleY + deltaYaw) % 360.0;
        angleX = clamp(angleX + deltaPitch, -89.0, -5.0);
        syncTransforms();
    }

    public void panBy(double dx, double dz) {
        pivotX += dx;
        pivotZ += dz;
        syncTransforms();
    }

    public void zoomBy(double deltaDistance) {
        distance = clamp(distance + deltaDistance, MIN_DISTANCE, MAX_DISTANCE);
        syncTransforms();
    }

    public void reset() {
        angleX = DEFAULT_ANGLE_X;
        angleY = DEFAULT_ANGLE_Y;
        distance = DEFAULT_DISTANCE;
        pivotX = 0.0;
        pivotY = 0.0;
        pivotZ = 0.0;
        syncTransforms();
    }

    public double getAngleX() {
        return angleX;
    }

    public double getAngleY() {
        return angleY;
    }

    public double getDistance() {
        return distance;
    }

    public double getPivotX() {
        return pivotX;
    }

    public double getPivotY() {
        return pivotY;
    }

    public double getPivotZ() {
        return pivotZ;
    }

    private void syncTransforms() {
        if (fxCamera == null) {
            return;
        }
        pivotTranslate.setX(pivotX);
        pivotTranslate.setY(pivotY);
        pivotTranslate.setZ(pivotZ);
        rotateY.setAngle(angleY);
        rotateX.setAngle(angleX);
        zoomTranslate.setZ(-distance);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}

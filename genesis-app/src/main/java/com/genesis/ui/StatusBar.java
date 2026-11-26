package com.genesis.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Bottom status bar displaying generation status, grid dimensions, and mesh statistics.
 */
public class StatusBar extends HBox {

    private final Label statusLabel;
    private final Label gridLabel;
    private final Label statsLabel;

    public StatusBar() {
        setPadding(new Insets(6, 14, 6, 14));
        setSpacing(16);
        getStyleClass().add("status-bar");

        statusLabel = new Label("Ready");
        gridLabel = new Label("Grid: 256x256");
        statsLabel = new Label("Vertices: 0 | Triangles: 0");

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        getChildren().addAll(statusLabel, leftSpacer, gridLabel, rightSpacer, statsLabel);
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public void setGridSize(int width, int height) {
        gridLabel.setText(String.format("Grid: %dx%d", width, height));
    }

    public void setMeshStats(int vertices, int triangles) {
        statsLabel.setText(String.format("Vertices: %,d | Triangles: %,d", vertices, triangles));
    }
}

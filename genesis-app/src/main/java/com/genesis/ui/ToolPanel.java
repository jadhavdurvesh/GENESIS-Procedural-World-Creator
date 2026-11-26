package com.genesis.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

/**
 * Left navigation sidebar listing world generation workspaces.
 */
public class ToolPanel extends VBox {

    public ToolPanel() {
        setPrefWidth(200);
        setPadding(new Insets(14));
        setSpacing(10);
        getStyleClass().add("tool-panel");

        Label brand = new Label("GENESIS");
        brand.getStyleClass().add("brand-title");

        Label subtitle = new Label("World Modules");
        subtitle.getStyleClass().add("section-header");

        Button terrainBtn = createToolButton("Terrain", true, "Procedural FBM heightmaps & biomes");
        Button ecoBtn = createToolButton("Ecosystem", false, "Coming Soon in Phase 3");
        Button weatherBtn = createToolButton("Weather", false, "Coming Soon in Phase 3");
        Button physicsBtn = createToolButton("Physics", false, "Coming Soon in Phase 4");
        Button exportBtn = createToolButton("Export", false, "Coming Soon in Phase 5");

        getChildren().addAll(brand, subtitle, terrainBtn, ecoBtn, weatherBtn, physicsBtn, exportBtn);
    }

    private Button createToolButton(String label, boolean enabled, String tooltipText) {
        Button button = new Button(label);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("tool-button");
        if (enabled) {
            button.getStyleClass().add("tool-button-active");
        } else {
            button.setDisable(true);
        }
        button.setTooltip(new Tooltip(tooltipText));
        return button;
    }
}

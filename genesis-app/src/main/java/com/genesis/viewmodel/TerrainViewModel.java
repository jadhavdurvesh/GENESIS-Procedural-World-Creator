package com.genesis.viewmodel;

import com.genesis.core.NativeEngine;
import com.genesis.renderer.Viewport;
import com.genesis.ui.PropertiesPanel;
import com.genesis.ui.StatusBar;
import javafx.application.Platform;

/**
 * Coordinates terrain generation on background threads and updates the 3D viewport and UI.
 */
public class TerrainViewModel {

    private final NativeEngine engine;
    private final Viewport viewport;
    private final PropertiesPanel propertiesPanel;
    private final StatusBar statusBar;

    public TerrainViewModel(
        NativeEngine engine,
        Viewport viewport,
        PropertiesPanel propertiesPanel,
        StatusBar statusBar
    ) {
        this.engine = engine;
        this.viewport = viewport;
        this.propertiesPanel = propertiesPanel;
        this.statusBar = statusBar;
    }

    public void generate() {
        long seed = propertiesPanel.getSeed();
        int width = propertiesPanel.getTerrainWidth();
        int height = propertiesPanel.getTerrainHeight();
        double scale = propertiesPanel.getNoiseScale();
        int octaves = propertiesPanel.getOctaves();
        double persistence = propertiesPanel.getPersistence();
        double lacunarity = propertiesPanel.getLacunarity();
        float heightScale = propertiesPanel.getHeightScale();

        statusBar.setStatus("Generating terrain...");
        statusBar.setGridSize(width, height);

        Thread worker = new Thread(() -> {
            long startNanos = System.nanoTime();
            float[] heightmap = engine.generateHeightmap(
                seed, width, height, scale, octaves, persistence, lacunarity
            );
            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;

            int vertices = width * height;
            int triangles = (width - 1) * (height - 1) * 2;
            String mode = engine.isNativeLoaded() ? "Rust Core" : "Fallback";

            Platform.runLater(() -> {
                viewport.setHeightScale(heightScale);
                viewport.setTerrain(heightmap, width, height);
                statusBar.setMeshStats(vertices, triangles);
                statusBar.setStatus(String.format("Done in %dms (%s v%s)", elapsedMs, mode, engine.getVersion()));
            });
        }, "genesis-terrain-gen");
        worker.setDaemon(true);
        worker.start();
    }
}

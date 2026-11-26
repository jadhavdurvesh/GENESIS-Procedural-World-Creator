package com.genesis.ui;

import com.genesis.core.NativeEngine;
import com.genesis.renderer.Viewport;
import com.genesis.viewmodel.TerrainViewModel;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/**
 * Main application window layout combining tool panel, 3D viewport, properties panel, and status bar.
 */
public class MainWindow {

    private final BorderPane root;
    private final Scene scene;
    private final ToolPanel toolPanel;
    private final PropertiesPanel propertiesPanel;
    private final StatusBar statusBar;
    private final Viewport viewport;
    private final TerrainViewModel terrainViewModel;

    public MainWindow() {
        root = new BorderPane();
        root.getStyleClass().add("main-root");

        toolPanel = new ToolPanel();
        propertiesPanel = new PropertiesPanel();
        statusBar = new StatusBar();
        viewport = new Viewport(800, 720);

        StackPane viewportHost = new StackPane(viewport);
        viewportHost.getStyleClass().add("viewport-host");
        viewport.widthProperty().bind(viewportHost.widthProperty());
        viewport.heightProperty().bind(viewportHost.heightProperty());

        root.setLeft(toolPanel);
        root.setCenter(viewportHost);
        root.setRight(propertiesPanel);
        root.setBottom(statusBar);

        NativeEngine engine = new NativeEngine();
        terrainViewModel = new TerrainViewModel(engine, viewport, propertiesPanel, statusBar);
        propertiesPanel.setOnGenerate(terrainViewModel::generate);
        propertiesPanel.setOnResetCamera(() -> viewport.getOrbitCamera().reset());

        scene = new Scene(root, 1280, 800);
        terrainViewModel.generate();
    }

    public Scene getScene() {
        return scene;
    }

    public BorderPane getRoot() {
        return root;
    }
}

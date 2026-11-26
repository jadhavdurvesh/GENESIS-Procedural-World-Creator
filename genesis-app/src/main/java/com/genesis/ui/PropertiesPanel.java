package com.genesis.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Right properties inspector for configuring terrain noise and mesh scale parameters.
 */
public class PropertiesPanel extends ScrollPane {

    private final TextField seedField;
    private final Spinner<Integer> widthSpinner;
    private final Spinner<Integer> heightSpinner;
    private final Slider scaleSlider;
    private final Slider octavesSlider;
    private final Slider persistenceSlider;
    private final Slider lacunaritySlider;
    private final Slider heightScaleSlider;
    private final Button generateButton;
    private final Button resetCameraButton;

    public PropertiesPanel() {
        setPrefWidth(260);
        setFitToWidth(true);
        getStyleClass().add("properties-panel");

        VBox content = new VBox(10);
        content.setPadding(new Insets(14));
        content.getStyleClass().add("properties-content");

        Label header = new Label("Terrain Parameters");
        header.getStyleClass().add("section-header");

        seedField = new TextField("42");
        widthSpinner = new Spinner<>(64, 1024, 256, 64);
        widthSpinner.setEditable(true);
        widthSpinner.setMaxWidth(Double.MAX_VALUE);

        heightSpinner = new Spinner<>(64, 1024, 256, 64);
        heightSpinner.setEditable(true);
        heightSpinner.setMaxWidth(Double.MAX_VALUE);

        scaleSlider = createSlider(0.001, 0.1, 0.02, 0.005);
        octavesSlider = createSlider(1, 10, 6, 1);
        octavesSlider.setSnapToTicks(true);
        octavesSlider.setMajorTickUnit(1);
        octavesSlider.setMinorTickCount(0);

        persistenceSlider = createSlider(0.1, 1.0, 0.5, 0.05);
        lacunaritySlider = createSlider(1.0, 4.0, 2.0, 0.1);
        heightScaleSlider = createSlider(10, 200, 50, 5);

        generateButton = new Button("Generate World");
        generateButton.setMaxWidth(Double.MAX_VALUE);
        generateButton.getStyleClass().add("primary-button");

        resetCameraButton = new Button("Reset Camera");
        resetCameraButton.setMaxWidth(Double.MAX_VALUE);
        resetCameraButton.getStyleClass().add("secondary-button");

        content.getChildren().addAll(
            header,
            labeled("Seed", seedField),
            labeled("Width", widthSpinner),
            labeled("Height", heightSpinner),
            labeledSlider("Noise Scale", scaleSlider, "%.3f"),
            labeledSlider("Octaves", octavesSlider, "%.0f"),
            labeledSlider("Persistence", persistenceSlider, "%.2f"),
            labeledSlider("Lacunarity", lacunaritySlider, "%.2f"),
            labeledSlider("Height Scale", heightScaleSlider, "%.0f"),
            generateButton,
            resetCameraButton
        );

        setContent(content);
    }

    private Slider createSlider(double min, double max, double value, double blockIncrement) {
        Slider slider = new Slider(min, max, value);
        slider.setBlockIncrement(blockIncrement);
        return slider;
    }

    private VBox labeled(String title, javafx.scene.Node control) {
        Label label = new Label(title);
        label.getStyleClass().add("field-label");
        return new VBox(4, label, control);
    }

    private VBox labeledSlider(String title, Slider slider, String format) {
        Label valueLabel = new Label(String.format("%s: " + format, title, slider.getValue()));
        valueLabel.getStyleClass().add("field-label");
        slider.valueProperty().addListener((obs, oldVal, newVal) ->
            valueLabel.setText(String.format("%s: " + format, title, newVal.doubleValue()))
        );
        return new VBox(4, valueLabel, slider);
    }

    public void setOnGenerate(Runnable callback) {
        generateButton.setOnAction(event -> {
            if (callback != null) {
                callback.run();
            }
        });
    }

    public void setOnResetCamera(Runnable callback) {
        resetCameraButton.setOnAction(event -> {
            if (callback != null) {
                callback.run();
            }
        });
    }

    public long getSeed() {
        try {
            return Long.parseLong(seedField.getText().trim());
        } catch (NumberFormatException ex) {
            return 42L;
        }
    }

    public int getTerrainWidth() {
        Integer value = widthSpinner.getValue();
        return value != null ? value : 256;
    }

    public int getTerrainHeight() {
        Integer value = heightSpinner.getValue();
        return value != null ? value : 256;
    }

    public double getNoiseScale() {
        return scaleSlider.getValue();
    }

    public int getOctaves() {
        return (int) Math.round(octavesSlider.getValue());
    }

    public double getPersistence() {
        return persistenceSlider.getValue();
    }

    public double getLacunarity() {
        return lacunaritySlider.getValue();
    }

    public float getHeightScale() {
        return (float) heightScaleSlider.getValue();
    }
}

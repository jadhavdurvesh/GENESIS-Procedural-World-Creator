package com.genesis.renderer;

import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

/**
 * Interactive 3D SubScene viewport rendering the procedural terrain mesh.
 */
public class Viewport extends SubScene {

    private final Group worldRoot;
    private final Group terrainContainer;
    private final Camera camera;
    private final PhongMaterial terrainMaterial;
    private float heightScale = 50.0f;

    public Viewport(double width, double height) {
        this(new Group(), width, height);
    }

    private Viewport(Group root, double width, double height) {
        super(root, width, height, true, SceneAntialiasing.BALANCED);
        this.worldRoot = root;
        this.terrainContainer = new Group();
        this.camera = new Camera();

        setFill(Color.web("#0f121d"));

        AmbientLight ambientLight = new AmbientLight(Color.rgb(120, 130, 150));
        PointLight sunLight = new PointLight(Color.rgb(255, 245, 225));
        sunLight.setTranslateX(300);
        sunLight.setTranslateY(-400);
        sunLight.setTranslateZ(-250);

        worldRoot.getChildren().addAll(terrainContainer, ambientLight, sunLight);

        WritableImage colorRamp = TerrainMesh.createElevationColorRamp();
        terrainMaterial = new PhongMaterial();
        terrainMaterial.setDiffuseMap(colorRamp);
        terrainMaterial.setSpecularColor(Color.rgb(40, 40, 45));

        camera.attachTo(this);
    }

    public void setHeightScale(float heightScale) {
        this.heightScale = heightScale;
    }

    public void setTerrain(float[] heightmap, int width, int height) {
        terrainContainer.getChildren().clear();

        TriangleMesh mesh = TerrainMesh.createMesh(heightmap, width, height, heightScale);
        MeshView meshView = new MeshView(mesh);
        meshView.setMaterial(terrainMaterial);
        meshView.setCullFace(CullFace.NONE);

        terrainContainer.getChildren().add(meshView);
    }

    public void clear() {
        terrainContainer.getChildren().clear();
    }

    public Camera getOrbitCamera() {
        return camera;
    }
}

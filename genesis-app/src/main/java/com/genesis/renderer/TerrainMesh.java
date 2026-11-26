package com.genesis.renderer;

import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.shape.VertexFormat;

/**
 * Builds a 3D {@link TriangleMesh} and biome elevation color ramp from a 2D heightmap.
 */
public final class TerrainMesh {

    private TerrainMesh() {}

    /**
     * Creates a centered {@link TriangleMesh} with computed vertex normals and elevation UVs.
     */
    public static TriangleMesh createMesh(
        float[] heightmap,
        int width,
        int height,
        float heightScale
    ) {
        if (heightmap == null || width < 2 || height < 2 || heightmap.length < width * height) {
            throw new IllegalArgumentException("Invalid heightmap dimensions");
        }

        TriangleMesh mesh = new TriangleMesh(VertexFormat.POINT_NORMAL_TEXCOORD);

        int vertexCount = width * height;
        float[] points = new float[vertexCount * 3];
        float[] normals = new float[vertexCount * 3];
        float[] texCoords = new float[vertexCount * 2];

        float halfW = (width - 1) * 0.5f;
        float halfH = (height - 1) * 0.5f;

        for (int z = 0; z < height; z++) {
            for (int x = 0; x < width; x++) {
                int idx = z * width + x;
                float h = heightmap[idx];
                float worldY = -h * heightScale; // JavaFX Y-axis points downward

                int pIdx = idx * 3;
                points[pIdx] = x - halfW;
                points[pIdx + 1] = worldY;
                points[pIdx + 2] = z - halfH;

                float hL = heightmap[z * width + Math.max(0, x - 1)];
                float hR = heightmap[z * width + Math.min(width - 1, x + 1)];
                float hD = heightmap[Math.max(0, z - 1) * width + x];
                float hU = heightmap[Math.min(height - 1, z + 1) * width + x];

                float nx = (hL - hR) * heightScale;
                float ny = -2.0f;
                float nz = (hD - hU) * heightScale;
                float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (len > 1e-5f) {
                    nx /= len;
                    ny /= len;
                    nz /= len;
                }
                normals[pIdx] = nx;
                normals[pIdx + 1] = ny;
                normals[pIdx + 2] = nz;

                int tIdx = idx * 2;
                texCoords[tIdx] = 0.5f;
                texCoords[tIdx + 1] = Math.max(0.01f, Math.min(0.99f, h));
            }
        }

        int quadCount = (width - 1) * (height - 1);
        int[] faces = new int[quadCount * 2 * 9];
        int f = 0;

        for (int z = 0; z < height - 1; z++) {
            for (int x = 0; x < width - 1; x++) {
                int tl = z * width + x;
                int tr = tl + 1;
                int bl = (z + 1) * width + x;
                int br = bl + 1;

                // Triangle 1: tl -> bl -> tr
                faces[f++] = tl; faces[f++] = tl; faces[f++] = tl;
                faces[f++] = bl; faces[f++] = bl; faces[f++] = bl;
                faces[f++] = tr; faces[f++] = tr; faces[f++] = tr;

                // Triangle 2: tr -> bl -> br
                faces[f++] = tr; faces[f++] = tr; faces[f++] = tr;
                faces[f++] = bl; faces[f++] = bl; faces[f++] = bl;
                faces[f++] = br; faces[f++] = br; faces[f++] = br;
            }
        }

        mesh.getPoints().addAll(points);
        mesh.getNormals().addAll(normals);
        mesh.getTexCoords().addAll(texCoords);
        mesh.getFaces().addAll(faces);
        return mesh;
    }

    /**
     * Generates a 1D elevation color ramp texture (ocean -> beach -> plains -> hills -> mountain -> snow).
     */
    public static WritableImage createElevationColorRamp() {
        int rampHeight = 256;
        WritableImage image = new WritableImage(1, rampHeight);
        PixelWriter writer = image.getPixelWriter();

        for (int y = 0; y < rampHeight; y++) {
            double h = y / (double) (rampHeight - 1);
            Color color;
            if (h < 0.25) {
                color = Color.web("#143a66").interpolate(Color.web("#1f5e9e"), h / 0.25);
            } else if (h < 0.38) {
                color = Color.web("#1f5e9e").interpolate(Color.web("#3385c6"), (h - 0.25) / 0.13);
            } else if (h < 0.43) {
                color = Color.web("#d9c28c");
            } else if (h < 0.62) {
                color = Color.web("#4d8b46").interpolate(Color.web("#2f6333"), (h - 0.43) / 0.19);
            } else if (h < 0.78) {
                color = Color.web("#6b6357").interpolate(Color.web("#8a7e72"), (h - 0.62) / 0.16);
            } else {
                color = Color.web("#8a7e72").interpolate(Color.web("#f2f6fa"), (h - 0.78) / 0.22);
            }
            writer.setColor(0, y, color);
        }

        return image;
    }
}

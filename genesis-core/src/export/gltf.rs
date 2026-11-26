//! glTF 2.0 terrain and asset exporter for Unity, Unreal, and Godot (Phase 5).

/// TODO: Implement binary glTF (.glb) mesh serialization in Phase 5.
pub fn export_heightmap_gltf(
    _heightmap: &[f32],
    _width: u32,
    _height: u32,
    _output_path: &str,
) -> Result<(), String> {
    Err("glTF export is scheduled for Phase 5".to_string())
}

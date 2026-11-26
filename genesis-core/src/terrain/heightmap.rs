//! 2D heightmap generation using FBM noise.

use crate::noise::fbm;

/// Generates a flat row-major heightmap of `width * height` normalized floats in `[0.0, 1.0]`.
pub fn generate(
    seed: u64,
    width: u32,
    height: u32,
    scale: f64,
    octaves: u32,
    persistence: f64,
    lacunarity: f64,
) -> Vec<f32> {
    let total = (width as usize) * (height as usize);
    let mut buffer = Vec::with_capacity(total);

    for y in 0..height {
        let ny = (y as f64) * scale;
        for x in 0..width {
            let nx = (x as f64) * scale;
            let value = fbm::fbm2d(nx, ny, seed, octaves, persistence, lacunarity);
            buffer.push((value as f32).clamp(0.0, 1.0));
        }
    }

    buffer
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_heightmap_dimensions_and_range() {
        let map = generate(42, 64, 48, 0.03, 5, 0.5, 2.0);
        assert_eq!(map.len(), 64 * 48);
        assert!(map.iter().all(|&h| (0.0..=1.0).contains(&h)));
    }

    #[test]
    fn test_heightmap_determinism() {
        let a = generate(7, 16, 16, 0.04, 4, 0.5, 2.0);
        let b = generate(7, 16, 16, 0.04, 4, 0.5, 2.0);
        assert_eq!(a, b);
    }
}

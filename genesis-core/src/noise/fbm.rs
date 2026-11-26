//! Fractal Brownian Motion (FBM) multi-octave noise layering.

use super::perlin;

/// Evaluates 2D Fractal Brownian Motion using layered Perlin octaves.
///
/// Output is normalized to `[0.0, 1.0]`.
pub fn fbm2d(
    x: f64,
    y: f64,
    seed: u64,
    octaves: u32,
    persistence: f64,
    lacunarity: f64,
) -> f64 {
    if octaves == 0 {
        return 0.5;
    }

    let mut total = 0.0;
    let mut frequency = 1.0;
    let mut amplitude = 1.0;
    let mut max_value = 0.0;

    for octave in 0..octaves {
        let octave_seed = seed.wrapping_add((octave as u64).wrapping_mul(0x9E37_79B9_7F4A_7C15));
        let sample = perlin::noise2d(x * frequency, y * frequency, octave_seed);
        total += sample * amplitude;
        max_value += amplitude;

        amplitude *= persistence;
        frequency *= lacunarity;
    }

    if max_value <= f64::EPSILON {
        return 0.5;
    }

    ((total / max_value) * 0.5 + 0.5).clamp(0.0, 1.0)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_fbm_normalized_range() {
        for i in 0..100 {
            let v = fbm2d((i as f64) * 0.05, (i as f64) * 0.07, 42, 6, 0.5, 2.0);
            assert!((0.0..=1.0).contains(&v), "fbm2d out of range: {v}");
        }
    }
}

//! Biome classification from normalized height, moisture, and temperature.

/// Biome identifiers matching the C ABI and Java renderer.
pub const BIOME_DEEP_OCEAN: i32 = 0;
pub const BIOME_OCEAN: i32 = 1;
pub const BIOME_BEACH: i32 = 2;
pub const BIOME_PLAINS: i32 = 3;
pub const BIOME_FOREST: i32 = 4;
pub const BIOME_HILLS: i32 = 5;
pub const BIOME_MOUNTAIN: i32 = 6;
pub const BIOME_SNOW: i32 = 7;

/// Classifies a point into a biome ID (`0..=7`) from normalized `[0.0, 1.0]` inputs.
pub fn classify(height: f32, moisture: f32, temperature: f32) -> i32 {
    if height < 0.22 {
        BIOME_DEEP_OCEAN
    } else if height < 0.36 {
        BIOME_OCEAN
    } else if height < 0.41 {
        BIOME_BEACH
    } else if height > 0.85 || (height > 0.72 && temperature < 0.28) {
        BIOME_SNOW
    } else if height > 0.72 {
        BIOME_MOUNTAIN
    } else if height > 0.60 {
        BIOME_HILLS
    } else if moisture > 0.52 {
        BIOME_FOREST
    } else {
        BIOME_PLAINS
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_biome_thresholds() {
        assert_eq!(classify(0.10, 0.5, 0.5), BIOME_DEEP_OCEAN);
        assert_eq!(classify(0.30, 0.5, 0.5), BIOME_OCEAN);
        assert_eq!(classify(0.39, 0.5, 0.5), BIOME_BEACH);
        assert_eq!(classify(0.50, 0.3, 0.6), BIOME_PLAINS);
        assert_eq!(classify(0.50, 0.7, 0.6), BIOME_FOREST);
        assert_eq!(classify(0.65, 0.5, 0.5), BIOME_HILLS);
        assert_eq!(classify(0.76, 0.5, 0.6), BIOME_MOUNTAIN);
        assert_eq!(classify(0.90, 0.5, 0.5), BIOME_SNOW);
    }
}

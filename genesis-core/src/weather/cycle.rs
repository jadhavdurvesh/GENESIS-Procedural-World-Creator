//! Day/night solar cycle calculations (Phase 3).

/// Solar lighting parameters for a given time of day.
#[derive(Debug, Clone, Copy, Default)]
pub struct SolarState {
    pub sun_elevation: f32,
    pub intensity: f32,
}

/// TODO: Implement full astronomical sun/moon orbit in Phase 3.
pub fn evaluate_cycle(time_of_day: f32) -> SolarState {
    let angle = time_of_day * std::f32::consts::TAU;
    SolarState {
        sun_elevation: angle.sin(),
        intensity: angle.sin().max(0.0),
    }
}

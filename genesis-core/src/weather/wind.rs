//! Global and local wind vector field simulation (Phase 3).

/// 2D wind velocity vector.
#[derive(Debug, Clone, Copy, Default)]
pub struct WindVector {
    pub vx: f32,
    pub vz: f32,
}

/// TODO: Implement orographic wind deflection over terrain in Phase 3.
pub fn sample_wind(_x: f32, _z: f32, _time: f32) -> WindVector {
    WindVector::default()
}

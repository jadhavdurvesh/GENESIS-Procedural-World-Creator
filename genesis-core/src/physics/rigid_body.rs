//! Rigid-body terrain collision and physics stress-testing (Phase 4).

/// Simple rigid body probe for terrain stability and slope testing.
#[derive(Debug, Clone, Copy, Default)]
pub struct RigidBody {
    pub x: f32,
    pub y: f32,
    pub z: f32,
    pub vx: f32,
    pub vy: f32,
    pub vz: f32,
    pub mass: f32,
}

/// TODO: Integrate heightfield collider and gravity step in Phase 4.
pub fn step_body(_body: &mut RigidBody, _dt: f32) {}

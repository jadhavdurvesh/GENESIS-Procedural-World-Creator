//! GENESIS Core Engine
//!
//! High-performance procedural generation engine exposed over a C ABI for
//! integration with the C bridge and Java desktop application.

pub mod ecosystem;
pub mod export;
pub mod noise;
pub mod physics;
pub mod terrain;
pub mod weather;

use std::ffi::CString;
use std::os::raw::c_char;
use std::slice;

const VERSION: &str = env!("CARGO_PKG_VERSION");

/// Returns a newly allocated C string containing the engine version.
/// Caller must free the returned pointer using `genesis_free_string`.
#[no_mangle]
pub extern "C" fn genesis_version() -> *const c_char {
    match CString::new(VERSION) {
        Ok(c_str) => c_str.into_raw(),
        Err(_) => std::ptr::null(),
    }
}

/// Frees a C string previously returned by `genesis_version`.
#[no_mangle]
#[allow(clippy::not_unsafe_ptr_arg_deref)]
pub extern "C" fn genesis_free_string(ptr: *const c_char) {
    if ptr.is_null() {
        return;
    }
    unsafe {
        let _ = CString::from_raw(ptr as *mut c_char);
    }
}

/// Generates a 2D normalized heightmap in `[0.0, 1.0]` using Fractal Brownian Motion.
///
/// Returns `0` on success, or a negative error code on invalid arguments.
#[no_mangle]
#[allow(clippy::not_unsafe_ptr_arg_deref, clippy::too_many_arguments)]
pub extern "C" fn genesis_generate_heightmap(
    seed: u64,
    width: u32,
    height: u32,
    scale: f64,
    octaves: u32,
    persistence: f64,
    lacunarity: f64,
    buffer: *mut f32,
) -> i32 {
    if buffer.is_null() || width == 0 || height == 0 || octaves == 0 || scale <= 0.0 {
        return -1;
    }

    let len = match (width as usize).checked_mul(height as usize) {
        Some(v) => v,
        None => return -2,
    };

    let data = terrain::heightmap::generate(
        seed,
        width,
        height,
        scale,
        octaves,
        persistence,
        lacunarity,
    );

    if data.len() != len {
        return -3;
    }

    unsafe {
        let out = slice::from_raw_parts_mut(buffer, len);
        out.copy_from_slice(&data);
    }

    0
}

/// Applies hydraulic erosion to an existing heightmap buffer in place.
///
/// Returns `0` on success, or a negative error code on invalid arguments.
#[no_mangle]
#[allow(clippy::not_unsafe_ptr_arg_deref)]
pub extern "C" fn genesis_apply_erosion(
    heightmap: *mut f32,
    width: u32,
    height: u32,
    iterations: u32,
) -> i32 {
    if heightmap.is_null() || width == 0 || height == 0 {
        return -1;
    }

    let len = match (width as usize).checked_mul(height as usize) {
        Some(v) => v,
        None => return -2,
    };

    unsafe {
        let slice_buf = slice::from_raw_parts_mut(heightmap, len);
        terrain::erosion::hydraulic_erosion(slice_buf, width, height, iterations);
    }

    0
}

/// Classifies a terrain cell into a biome ID (`0..=7`).
#[no_mangle]
pub extern "C" fn genesis_classify_biome(height: f32, moisture: f32, temperature: f32) -> i32 {
    terrain::biome::classify(height, moisture, temperature)
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::ffi::CStr;

    #[test]
    fn test_version_ffi() {
        let ptr = genesis_version();
        assert!(!ptr.is_null());
        let version = unsafe { CStr::from_ptr(ptr).to_str().unwrap() };
        assert_eq!(version, "0.1.0");
        genesis_free_string(ptr);
    }

    #[test]
    fn test_generate_heightmap_ffi() {
        let width = 32u32;
        let height = 32u32;
        let mut buf = vec![0.0f32; (width * height) as usize];

        let rc = genesis_generate_heightmap(42, width, height, 0.05, 4, 0.5, 2.0, buf.as_mut_ptr());
        assert_eq!(rc, 0);
        assert!(buf.iter().all(|&v| (0.0..=1.0).contains(&v)));
    }

    #[test]
    fn test_generate_heightmap_invalid_args() {
        let mut buf = [0.0f32; 4];
        assert!(genesis_generate_heightmap(1, 0, 2, 0.1, 4, 0.5, 2.0, buf.as_mut_ptr()) < 0);
        assert!(genesis_generate_heightmap(1, 2, 2, 0.1, 4, 0.5, 2.0, std::ptr::null_mut()) < 0);
    }

    #[test]
    fn test_erosion_and_biome_ffi() {
        let mut buf = vec![0.5f32; 16];
        assert_eq!(genesis_apply_erosion(buf.as_mut_ptr(), 4, 4, 10), 0);
        assert!(genesis_apply_erosion(std::ptr::null_mut(), 4, 4, 10) < 0);

        assert_eq!(genesis_classify_biome(0.1, 0.5, 0.5), 0);
        assert_eq!(genesis_classify_biome(0.95, 0.5, 0.1), 7);
    }
}

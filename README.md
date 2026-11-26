# GENESIS — Procedural World Creator

![CI](https://github.com/USERNAME/GENESIS/actions/workflows/ci.yml/badge.svg)

**GENESIS** is a native Windows desktop procedural world generator powered by a **hybrid Rust + C + Java** architecture. It combines a high-performance Rust mathematical simulation core, a clean C ABI bridge contract, and a Java 21 + JavaFX 3D desktop studio for real-time terrain visualization and parameter tuning.

> _Screenshot placeholder — capture from the JavaFX 3D viewport after building via GitHub Actions._

---

## Architecture

GENESIS separates compute-intensive simulation from UI and 3D rendering across three languages:

```mermaid
flowchart TB
    Java["Java 21 Desktop App (JavaFX UI + 3D Viewport + JNA FFI)"]
    C["C Bridge Layer (genesis.h C ABI Contract + Buffer Helpers)"]
    Rust["Rust Core Engine (genesis_core.dll — Noise, Terrain, Erosion, Biomes)"]

    Java -->|"JNA FFI"| C
    C -->|"extern C / #[no_mangle]"| Rust
```

### Tech Stack

| Layer | Language / Tech | Version | Purpose |
|---|---|---|---|
| **Core Engine** | Rust (`cdylib` + `rlib`) | Stable (2021 edition) | Deterministic noise, FBM heightmaps, biome classification, future erosion/ecosystem/weather/physics |
| **FFI Bridge** | C11 + CMake | C11 / CMake 3.20+ | C ABI header contract (`genesis.h`) and native buffer allocation helpers |
| **Desktop App** | Java + JavaFX + JNA | Java 21 / JavaFX 21.0.2 / JNA 5.14.0 | Dark-themed desktop studio, interactive 3D mesh viewport, orbit camera, background generation |
| **CI / CD** | GitHub Actions | `windows-latest` | Automated compilation, Clippy linting, CMake header checks, JUnit/Cargo tests, release packaging |

---

## Features

- ✅ **Deterministic 2D Perlin Noise & FBM** — Multi-octave Fractal Brownian Motion in pure Rust (`genesis-core`)
- ✅ **Biome Classification** — Threshold-based biome IDs (`DeepOcean` through `Snow`) exposed via C ABI
- ✅ **C ABI Contract** — Explicit header specification (`genesis-bridge/include/genesis.h`) compiled and verified via CMake
- ✅ **Interactive 3D Viewport** — JavaFX 3D `TriangleMesh` with computed vertex normals, elevation color ramp, orbit/pan/zoom camera
- ✅ **Graceful Fallback** — Pure-Java fallback terrain generator if `genesis_core.dll` is not present
- 🔜 **Hydraulic Erosion & Simplex/Worley Noise** (Phase 2)
- 🔜 **Ecosystem & Weather Simulation** (Phase 3)
- 🔜 **Physics Testing** (Phase 4)
- 🔜 **glTF 2.0 Game Engine Export** (Phase 5)

---

## Project Structure

```text
GENESIS/
├── .github/workflows/
│   ├── ci.yml                  # Build, lint, and test Rust + C + Java on windows-latest
│   └── release.yml             # Tag-triggered Windows release bundle
├── genesis-core/               # Rust core library -> genesis_core.dll
│   ├── Cargo.toml
│   └── src/
│       ├── lib.rs              # extern "C" FFI exports + tests
│       ├── noise/              # Perlin, FBM, Simplex (stub), Worley (stub)
│       ├── terrain/            # Heightmap, biome classifier, erosion (stub)
│       ├── ecosystem/          # Flora & fauna stubs
│       ├── weather/            # Clouds, wind, solar cycle stubs
│       ├── physics/            # Rigid-body terrain test stub
│       └── export/             # glTF 2.0 export stub
├── genesis-bridge/             # C ABI header & buffer helpers
│   ├── CMakeLists.txt
│   ├── include/genesis.h
│   └── src/bridge.c
├── genesis-app/                # Java 21 + JavaFX desktop application
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── src/
│       ├── main/java/com/genesis/
│       │   ├── App.java
│       │   ├── core/NativeEngine.java
│       │   ├── renderer/       # Viewport, Camera, TerrainMesh, ShaderProgram
│       │   ├── ui/             # MainWindow, ToolPanel, PropertiesPanel, StatusBar
│       │   └── viewmodel/      # TerrainViewModel, WorldViewModel
│       ├── main/resources/     # GLSL shaders (future) & dark-theme.css
│       └── test/java/com/genesis/
├── .gitignore
├── LICENSE
└── README.md
```

---

## FFI Architecture

1. **Rust (`genesis-core/src/lib.rs`)** exports `#[no_mangle] pub extern "C"` symbols (`genesis_version`, `genesis_free_string`, `genesis_generate_heightmap`, `genesis_apply_erosion`, `genesis_classify_biome`) into `genesis_core.dll`.
2. **C (`genesis-bridge/include/genesis.h`)** defines the canonical C ABI signatures and provides buffer indexing/allocation helpers (`bridge.c`).
3. **Java (`genesis-app/.../NativeEngine.java`)** loads `genesis_core` via JNA (`GENESIS_CORE_LIB` / `-Djna.library.path`), allocates off-heap `Memory`, invokes Rust directly, and marshals the `float[]` heightmap into the JavaFX 3D `TriangleMesh`.

---

## Building & CI (Zero Local Execution)

All builds, linting, and tests run on **GitHub Actions** (`windows-latest`) via [`.github/workflows/ci.yml`](.github/workflows/ci.yml):

- **Triggers**: Automatically on `push` (`main`, `master`, `develop`), `pull_request` (`main`, `master`), or manually via **Actions → GENESIS CI → Run workflow** (`workflow_dispatch`).
- **Pipeline stages**:
  1. Build `genesis-core` (`cargo build --release`), run `cargo test`, enforce `cargo clippy --all-targets -- -D warnings`.
  2. Configure & build `genesis-bridge` with CMake to validate `genesis.h` and `bridge.c`.
  3. Build `genesis-app` with JDK 21 & Gradle 8.5 and run JUnit 5 tests linked against the compiled `genesis_core.dll`.
  4. Upload `genesis_core.dll` and the built Java JAR artifacts.

### Development Workflow

1. Edit source files locally.
2. Stage, commit, and push changes to GitHub (`git add`, `git commit`, `git push`).
3. Inspect the GitHub Actions run logs and download build artifacts from the Actions tab.

---

## Roadmap

- **Phase 1 — Foundation**: Rust Perlin/FBM heightmaps, C ABI bridge, JavaFX 3D viewport, CI/CD pipeline *(Complete)*
- **Phase 2 — Terrain Depth**: Hydraulic/thermal erosion, Simplex & Worley noise, moisture/temperature maps
- **Phase 3 — Living World**: Procedural flora/fauna placement, wind, clouds, day/night cycle
- **Phase 4 — Physics**: Rigid-body slope & collision stress testing
- **Phase 5 — Game Engine Export**: Binary glTF 2.0 (`.glb`), heightmap PNG, and material exports for Unity/Unreal/Godot

---

## License

Licensed under the [MIT License](LICENSE).

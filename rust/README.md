# RvSystem Monitor - Rust Backend

This directory contains the Rust backend for the RvSystem Monitor Android application.

## Overview

Kotlin reads `/proc` and `/sys` directly, so this crate holds only the probes the JVM cannot
perform. Today that is the Vulkan driver query, because Java has no FFI for `dlopen`/`dlsym`.
Results cross into Kotlin as strings through **JNI (Java Native Interface)**.

## Project Structure

- `src/lib.rs`: Entry point for the JNI bridge. Contains the functions called by Kotlin.
- `src/macros.rs`: Project-wide macros, including the core `jni_fn!` boilerplate reducer.
- `src/drivers/`: Hardware driver interfaces.
    - `gpu/vulkan/`: Logic for retrieving Vulkan version and driver details.

Everything else that used to live here (`kernel/cpu.rs`, `kernel/thermal.rs`, `mm/memory.rs`) is
now Kotlin under `app/src/main/java/com/rve/systemmonitor/utils/`. Add new `/proc` or `/sys`
readers there, not in this crate.

## Building

This project is typically built as a dynamic library (`.so`) for Android using `cargo-ndk`.

### Prerequisites

1. **Rust**: Install via [rustup.rs](https://rustup.rs/).
2. **Android NDK**: Ensure the NDK is installed via Android Studio.
3. **cargo-ndk**: Install it using:
   ```bash
   cargo install cargo-ndk --locked
   ```
4. **Target Architectures**: Add the two Android targets built by Gradle:
   ```bash
   rustup target add aarch64-linux-android armv7-linux-androideabi
   ```

The Rust toolchain and those targets are declared in `../rust-toolchain.toml`. The app build also
requires Android NDK `30.0.16248370`; the Gradle task `:app:buildRustLibraries` uses that NDK and
only emits `arm64-v8a` and `armeabi-v7a` native libraries, matching `app/build.gradle.kts`.

### Build Command

To build for the primary Android architectures:

```bash
cargo ndk -t arm64-v8a -t armeabi-v7a -o ../app/src/main/jniLibs build --release
```

The resulting libraries will be located in `app/src/main/jniLibs` and are managed by the Gradle
task `:app:buildRustLibraries`.

## JNI Integration

The Rust functions are mapped to the corresponding Kotlin utility objects.

### The `jni_fn!` Macro
To minimize the significant boilerplate and safety risks associated with JNI, this project uses a custom `jni_fn!` macro (defined in `src/macros.rs`). It handles:
- **Environment Unwrapping**: Automatically manages `EnvUnowned` and `with_env` calls.
- **Error Propagation**: Converts Rust `Result` types into JNI-compatible returns, logging errors to the Android logcat automatically via `jni::errors::LogErrorAndDefault`.
- **Mangle Safety**: Applies `#[unsafe(no_mangle)]` and `pub extern "system"` automatically.

### FFI Entry Points

| Rust symbol                              | Kotlin method             |
|:-----------------------------------------|:--------------------------|
| `Java_..._crateVersion`                  | `DeviceUtils.crateVersion()`|
| `Java_..._vulkanInfo`                    | `GpuUtils.vulkanInfo()`   |

> **Symbol safety**: each symbol encodes the Kotlin package, object and method name, so renaming
> either side breaks the binding silently: the Kotlin `runCatching` wrappers turn the resulting
> `UnsatisfiedLinkError` into an empty string. Verify on a device after touching either side.

## Documentation

You can generate the HTML documentation for this crate by running:

```bash
cargo doc --open
```

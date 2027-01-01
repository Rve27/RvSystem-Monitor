# AGENTS.md

## Architecture

- Single-activity hybrid app: `RvSystemMonitorApplication` (`@HiltAndroidApp`, initializes `ShizukuManager` + `PrivilegedAccess`) → `MainActivity` (sole activity) → `AppNavigation`. `Route.Main` hosts `RvSystemMonitorApp`.
- Layering: `domain/model` + `domain/repository` (interfaces), `data/repository` (`*Impl`), `data/remote`, `data/di`, `ui/{screens,viewmodel,components,navigation,theme}`. Native wrappers (`utils/*Utils.kt`) and privileged access (`privileged/`, `root/`, `shizuku/`, `service/`) sit outside these layers and are called directly by repositories. New repository = interface + impl + `@Binds` binding in `data/di/DataModule.kt`.
- UI is Material 3 Expressive with Navigation 3 (`androidx.navigation3`) — no NavController/`navigation-compose`. Routes are `@Serializable` `NavKey`s in `ui/navigation/Route.kt`, navigated via the custom `Navigator`/`NavBackStack`; register entries in `ui/navigation/Navigation.kt` and wrap callbacks in `dropUnlessResumed { navigator.navigate(...) }`.
- The Compose compiler treats external types as stable via root `compose_stability.conf` (`stabilityConfigurationFiles` in `app/build.gradle.kts`), which covers `com.rve.systemmonitor.domain.model.**`, `kotlin.Pair`, and `java.io.File` — don't add `@Immutable`/`@Stable` to domain models to satisfy Compose, and edit that file rather than annotating third-party types.
- Live repository streams poll via `FlowUtils.pollingFlow(tag, delayMillis) { ... }` (delay from `SettingsRepository`, already `flowOn(Dispatchers.IO)`) and `shareIn(ApplicationScope, WhileSubscribed(5000), replay = 1)` — don't hand-roll polling loops in ViewModels.
- Route privileged shell commands through `PrivilegedAccess.executeCommand`. Shizuku and root toggles are mutually exclusive with **no fallback** between them; if stale/imported settings enable both, Shizuku wins. Readings needing root/Shizuku may be unavailable — degrade to unavailable/empty rather than crash.

## Rust / JNI

- `rust/` crate `rvsystem_monitor` (cdylib) polls `/proc`/`/sys`; modules mirror the kernel layout: `kernel/{cpu,thermal}`, `mm/memory`, `drivers/gpu/vulkan`.
- New natives must use `jni_fn!` (`rust/src/macros.rs`; also has `jni_double_array!`/`jni_long_array!`). The Rust symbol name encodes the Kotlin package/object/method (`Java_com_rve_systemmonitor_utils_CpuUtils_...`), so the Kotlin side is a private `@JvmStatic external fun` in a `utils` object whose `init` calls `NativeLoader.load()` (`System.loadLibrary("rvsystem_monitor")`). Renaming/moving either side breaks JNI — and the `runCatching` wrappers swallow it into empty/`0` defaults, so mismatches fail silently.
- The bridge is batch-first: one call returns a whole dataset as a positional `DoubleArray`/`LongArray`. Indices are the contract — e.g. memory RAM `[0..8]` + ZRAM `[9..13]` (`map_ram_data`/`map_zram_data` in `lib.rs` ↔ `MemoryUtils`), CPU dynamic `[cpuTemp, (freq, temp) per core]` (`CpuRepositoryImpl` reads `1 + i*2`/`2 + i*2`). Append new fields; never reorder, and change both sides together. A few per-core natives exist; don't add new per-field calls.

## Build

- Prerequisites: JDK 21, Android SDK platform 37.2, Build Tools 37.0.0, NDK **exactly** `30.0.16248370` (other r30 patches produce different binaries), Rust from `rust-toolchain.toml` (1.100.1, targets `aarch64-linux-android` + `armv7-linux-androideabi`), and `cargo install cargo-ndk --locked`. Set `ANDROID_HOME` or `sdk.dir` in `local.properties`.
- `preBuild` depends on `:app:buildRustLibraries` (`cargo ndk -t armeabi-v7a -t arm64-v8a -o ../app/src/main/jniLibs build --release`), which writes into the gitignored `jniLibs`. It declares `rust/src`, `Cargo.toml`/`Cargo.lock`, and `rust-toolchain.toml` as inputs, so Gradle skips cargo entirely while Rust is untouched; any Rust edit recompiles the whole crate (~20s — `lto` + `codegen-units = 1` across both ABIs). Only `arm64-v8a`/`armeabi-v7a` are built (matches `abiFilters`); don't edit or commit the `.so` files.
- Flavors: `github` (`BuildConfig.ENABLE_UPDATER=true`) and `fdroid` (`false`). Updater code compiles in both — gate updater calls/UI on `BuildConfig.ENABLE_UPDATER` (see `MainActivity`, `SetupScreen`, `AppSettingsScreen`) instead of deleting it. Also note the custom `profile` build type (release + minify, debug-signed, `.profile` suffix) — profile jank/startup with `installGithubProfile`, never a debuggable build. `androidx.compose.runtime.tracing` is wired into both `debug` and `profile` (so traces show `compose.composition`/`compose.recomposition` slices); LeakCanary is `debug`-only.
- Commands: `./gradlew assembleGithubRelease` / `assembleFdroidRelease`, `./gradlew installGithubDebug`, `./gradlew assembleGithubDebug` (what CI runs).
- App `versionCode`/`versionName` are hardcoded in `app/build.gradle.kts`, not in the version catalog.

## Tests & style

- Unit tests (JUnit4, `app/src/test`): `./gradlew testGithubDebugUnitTest`. Single class: `./gradlew testGithubDebugUnitTest --tests "com.rve.systemmonitor.ui.navigation.NavigatorTest"`. Instrumented tests in `app/src/androidTest` need a device/emulator (`connectedAndroidTest`).
- CI (`.github/workflows/android.yml`) only runs `assembleGithubDebug` — it never runs tests, Spotless, or Rust fmt/clippy. Run checks locally.
- Kotlin: `./gradlew spotlessApply` (Spotless also covers `*.kts`). One committed file (`ui/icons/NotificationsActiveFilled.kt`) carries pre-existing drift, so `spotlessApply` rewrites ~176 unrelated lines — revert it or land it as its own `style:` commit to keep diffs focused. `.editorconfig` sets `ktlint_code_style=android_studio`, max line length 140, and disables many stock ktlint rules — follow it, not ktlint defaults. Rust: `cargo fmt` from `rust/`.
- Add versions/dependencies only in `gradle/libs.versions.toml` (repositories are centralized in `settings.gradle.kts` with `FAIL_ON_PROJECT_REPOS` — don't add repos in `app/build.gradle.kts`).
- Commits follow Conventional Commits with a scope: `feat(ui): ...`, `fix(navigation): ...`, `build(deps): ...`.

## Gotchas

- `signing.properties` (template: `signing.properties.example`), `*.jks`, and `local.properties` are gitignored secrets. Release signing is silently skipped (unsigned release) when `signing.properties` is absent/empty.
- Compose experimental opt-ins for Material3, Material3 Adaptive, Foundation, and Layout are set globally via `freeCompilerArgs` in `app/build.gradle.kts` — don't add `@OptIn` for those (other experimental APIs still need it).
- `AGENTS.md` is tracked and committed — update it in the same commit as the change it documents. Gitignored instead: `.qoder/`, `GEMINI.md`, `.skills/`, `build/`, `local.properties`, `signing.properties`, `*.jks`, `rust/target/`, `app/src/main/jniLibs/`.
- Driving the app on a device: the debug APK installs as `com.rve.systemmonitor.debug` (`applicationIdSuffix`), not the code package. The bottom nav holds only Home/CPU/Memory/Battery — GPU, Network, and Sensors are entered from their Home cards, and a fresh install opens with a 4-step setup sheet (tap Skip through it).

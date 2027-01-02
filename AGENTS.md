# AGENTS.md

## Architecture

- Single-activity hybrid app: `RvSystemMonitorApplication` (`@HiltAndroidApp`, initializes `ShizukuManager` + `PrivilegedAccess`) → `MainActivity` (sole activity) → `AppNavigation`. `Route.Main` hosts `RvSystemMonitorApp`.
- Layering: `domain/model` + `domain/repository` (interfaces), `data/repository` (`*Impl`), `data/remote`, `data/di`, `ui/{screens,viewmodel,components,navigation,theme}`. Native wrappers (`utils/*Utils.kt`) and privileged access (`privileged/`, `root/`, `shizuku/`, `service/`) sit outside these layers and are called directly by repositories. New repository = interface + impl + `@Binds` binding in `data/di/DataModule.kt`.
- UI is Material 3 Expressive with Navigation 3 (`androidx.navigation3`) — no NavController/`navigation-compose`. Routes are `@Serializable` `NavKey`s in `ui/navigation/Route.kt`, navigated via the custom `Navigator`/`NavBackStack`; register entries in `ui/navigation/Navigation.kt` and wrap callbacks in `dropUnlessResumed { navigator.navigate(...) }`.
- The Compose compiler treats external types as stable via root `compose_stability.conf` (`stabilityConfigurationFiles` in `app/build.gradle.kts`), which covers `com.rve.systemmonitor.domain.model.**`, `kotlin.Pair`, and `java.io.File` — don't add `@Immutable`/`@Stable` to domain models to satisfy Compose, and edit that file rather than annotating third-party types.
- Live repository streams poll via `FlowUtils.pollingFlow(tag, delayMillis) { ... }` (delay from `SettingsRepository`, already `flowOn(Dispatchers.IO)`) and `shareIn(ApplicationScope, WhileSubscribed(5000), replay = 1)` — don't hand-roll polling loops in ViewModels.
- Route privileged shell commands through `PrivilegedAccess.executeCommand`. Shizuku and root toggles are mutually exclusive with **no fallback** between them; if stale/imported settings enable both, Shizuku wins. Readings needing root/Shizuku may be unavailable — degrade to unavailable/empty rather than crash.

## Rust / JNI

- The `rust/` crate `rvsystem_monitor` (cdylib) holds only what needs FFI: the Vulkan driver probe (`drivers/gpu/vulkan`, via `dlopen`/`dlsym`) and the crate-version string. Every `/proc` and `/sys` reading is Kotlin now — `utils/{MeminfoParser,CpuTicksParser,ThermalZoneRanker,Sysfs,CpuTopology,ThermalSensors}.kt`. Add new kernel-file readers there, not in Rust.
- Two FFI entry points remain (`DeviceUtils.crateVersion`, `GpuUtils.vulkanInfo`), both `private external fun` returning `String` (`vulkanInfo` also carries `@JvmStatic`), declared in objects whose `init` calls `RustLoader.load()` (`System.loadLibrary("rvsystem_monitor")`). `jni_fn!` (`rust/src/macros.rs`) is the only macro left; the Rust symbol encodes the Kotlin package/object/method, so renaming either side breaks the binding — and the `runCatching` wrappers swallow that into `""` silently.
- `Sysfs.firstReadable(paths)` returns the chosen *path*, and `CpuTopology`/`ThermalSensors` cache that selection (kernels differ on `cpu<N>/cpufreq` vs `cpufreq/policy<N>`) while re-reading only the content; thermal zone picks are pinned the same way so the reported sensor cannot drift between polls. Keep the unit heuristic (`>1000 → ÷1000`, `>150 → ÷10`) and the `5 < t < 120` plausibility window when touching those readers.
- CPU load comes from `/proc/stat` text, which the app uid cannot read on some devices: `CpuRepositoryImpl` tries the direct read, then `cat /proc/stat` through `PrivilegedAccess`, then `CpuUtils.calculateCpuLoadFromIdleCounters()`, and records which one worked in `CPU.loadSource`. A `CpuLoads` value of `-1.0` means "no second sample yet", not 0%.

## Build

- Prerequisites: JDK 21, Android SDK platform 37.2, Build Tools 37.0.0, NDK **exactly** `30.0.16248370` (other r30 patches produce different binaries), Rust from `rust-toolchain.toml` (1.100.1, targets `aarch64-linux-android` + `armv7-linux-androideabi`), and `cargo install cargo-ndk --locked`. Set `ANDROID_HOME` or `sdk.dir` in `local.properties`.
- `preBuild` depends on `:app:buildRustLibraries` (`cargo ndk -t armeabi-v7a -t arm64-v8a -o ../app/src/main/jniLibs build --release`), which writes into the gitignored `jniLibs`. It declares `rust/src`, `Cargo.toml`/`Cargo.lock`, and `rust-toolchain.toml` as inputs, so Gradle skips cargo entirely while Rust is untouched; any Rust edit recompiles the whole crate (~1s now that only the Vulkan probe compiles; `lto` + `codegen-units = 1` across both ABIs). Only `arm64-v8a`/`armeabi-v7a` are built (matches `abiFilters`); don't edit or commit the `.so` files.
- Flavors: `github` (`BuildConfig.ENABLE_UPDATER=true`) and `fdroid` (`false`). Updater code compiles in both — gate updater calls/UI on `BuildConfig.ENABLE_UPDATER` (see `MainActivity`, `SetupScreen`, `AppSettingsScreen`) instead of deleting it. Also note the custom `profile` build type (release + minify, debug-signed, `.profile` suffix) — profile jank/startup with `installGithubProfile`, never a debuggable build. `androidx.compose.runtime.tracing` is wired into both `debug` and `profile` (so traces show `compose.composition`/`compose.recomposition` slices); LeakCanary is `debug`-only.
- Commands: `./gradlew assembleGithubRelease` / `assembleFdroidRelease`, `./gradlew installGithubDebug`, `./gradlew assembleGithubDebug` (what CI runs).
- App `versionCode`/`versionName` are hardcoded in `app/build.gradle.kts`, not in the version catalog.

## Tests & style

- Unit tests (JUnit4, `app/src/test`): `./gradlew testGithubDebugUnitTest`. Single class: `./gradlew testGithubDebugUnitTest --tests "com.rve.systemmonitor.ui.navigation.NavigatorTest"`. Instrumented tests in `app/src/androidTest` need a device/emulator (`connectedAndroidTest`); `utils/SysfsReadersTest` is the only check that sysfs path resolution and the thermal-zone heuristics work, so run it after touching `CpuTopology`/`ThermalSensors`.
- CI (`.github/workflows/android.yml`) only runs `assembleGithubDebug` — it never runs tests, Spotless, or Rust fmt/clippy. Run checks locally. It has `paths-ignore` for `docs/**` and `**.md`, so website/prose-only pushes never trigger a build; anything that touches app code does.
- Kotlin: `./gradlew spotlessApply` (Spotless also covers `*.kts`). One committed file (`ui/icons/NotificationsActiveFilled.kt`) carries pre-existing drift, so `spotlessApply` rewrites ~176 unrelated lines — revert it or land it as its own `style:` commit to keep diffs focused. `.editorconfig` sets `ktlint_code_style=android_studio`, max line length 140, and disables many stock ktlint rules — follow it, not ktlint defaults. Rust: `cargo fmt` from `rust/`.
- Add versions/dependencies only in `gradle/libs.versions.toml` (repositories are centralized in `settings.gradle.kts` with `FAIL_ON_PROJECT_REPOS` — don't add repos in `app/build.gradle.kts`).
- Commits follow Conventional Commits with a scope: `feat(ui): ...`, `fix(navigation): ...`, `build(deps): ...`.

## Gotchas

- `signing.properties` (template: `signing.properties.example`), `*.jks`, and `local.properties` are gitignored secrets. Release signing is silently skipped (unsigned release) when `signing.properties` is absent/empty.
- Compose experimental opt-ins for Material3, Material3 Adaptive, Foundation, and Layout are set globally via `freeCompilerArgs` in `app/build.gradle.kts` — don't add `@OptIn` for those (other experimental APIs still need it).
- `AGENTS.md` is tracked and committed — update it in the same commit as the change it documents. Gitignored instead: `.qoder/`, `GEMINI.md`, `.skills/`, `build/`, `local.properties`, `signing.properties`, `*.jks`, `rust/target/`, `app/src/main/jniLibs/`.
- Driving the app on a device: the debug APK installs as `com.rve.systemmonitor.debug` (`applicationIdSuffix`), not the code package. The bottom nav holds only Home/CPU/Memory/Battery — GPU, Network, and Sensors are entered from their Home cards, and a fresh install opens with a 4-step setup sheet (tap Skip through it).

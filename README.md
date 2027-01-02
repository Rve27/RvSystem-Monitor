# RvSystem Monitor

[![Latest Release](https://img.shields.io/github/v/release/Rve27/RvSystem-Monitor)](https://github.com/Rve27/RvSystem-Monitor/releases)
[![Downloads](https://img.shields.io/github/downloads/Rve27/RvSystem-Monitor/total?logo=github&color=FF69B4)](https://github.com/Rve27/RvSystem-Monitor/releases)
[![IzzyOnDroid](https://img.shields.io/endpoint?url=https://apt.izzysoft.de/fdroid/api/v1/shield/com.rve.systemmonitor&label=IzzyOnDroid)](https://apt.izzysoft.de/fdroid/index/apk/com.rve.systemmonitor)
[![IzzyOnDroid Yearly Downloads](https://img.shields.io/badge/dynamic/json?url=https://dlstats.izzyondroid.org/iod-stats-collector/stats/basic/yearly/rolling.json&query=$.['com.rve.systemmonitor']&label=IzzyOnDroid%20yearly%20downloads)](https://apt.izzysoft.de/packages/com.rve.systemmonitor)
[![Ko-Fi](https://img.shields.io/badge/Ko--fi-F16061?logo=ko-fi&logoColor=white&style=flat)](https://ko-fi.com/rve27)

RvSystem Monitor is an Android app for viewing CPU, GPU, memory, battery, and network information. It includes a floating monitoring overlay and adjustable refresh intervals.

Requires Android 14 or newer. Some readings require root or Shizuku, and availability varies by device.

## Features

- CPU frequencies, governors, temperatures, and usage.
- GPU information and OpenGL ES and Vulkan capabilities.
- Memory and storage usage.
- Battery status, temperature, current, and power readings.
- Network traffic, connection information, and speed tests.
- Configurable monitoring overlay, themes, and settings backup.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_1.jpg" width="260" /><br /><sub>Device, OS, display, SoC and GPU at a glance</sub></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_2.jpg" width="260" /><br /><sub>Per-core frequency, temperature, governor and CPU times</sub></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_3.jpg" width="260" /><br /><sub>RAM, ZRAM, storage and the meminfo breakdown</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_4.jpg" width="260" /><br /><sub>Discharge curve, cycle count and deep sleep</sub></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_5.jpg" width="260" /><br /><sub>Floating overlay with RAM, battery and CPU temperature</sub></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/screenshot_6.jpg" width="260" /><br /><sub>Material You themes, AMOLED mode and blur strength</sub></td>
  </tr>
</table>

## Build

### Prerequisites

- JDK 21.
- Android SDK platform 37.2 and Build Tools 37.0.0.
- Android NDK `30.0.16248370`. Use this exact version for reproducible builds.
- Rust toolchain specified in `rust-toolchain.toml`, with the Android targets listed there.
- cargo-ndk: `cargo install cargo-ndk --locked`.

Set `ANDROID_HOME` or configure `sdk.dir` in `local.properties` to point to your Android SDK.

### Build the application

Clone the repository:

```bash
git clone https://github.com/Rve27/RvSystem-Monitor.git
cd RvSystem-Monitor
```

Build the GitHub variant, which includes the in-app updater:

```bash
./gradlew assembleGithubRelease
```

Or build the F-Droid variant, without the updater:

```bash
./gradlew assembleFdroidRelease
```

The Rust library is built automatically by Gradle. Release signing can be configured using `signing.properties.example` as a template for `signing.properties`.

To install a debug build on a connected Android device:

```bash
./gradlew installGithubDebug
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

## Support

- [GitHub Issues](https://github.com/Rve27/RvSystem-Monitor/issues) for bug reports and feature requests.
- [Telegram Group](https://t.me/rve_enterprises) for discussion.
- [Ko-fi](https://ko-fi.com/rve27) to support development.

## License

Licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) for details.

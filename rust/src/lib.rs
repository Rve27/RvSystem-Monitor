//! # RvSystem Monitor Rust Backend
//!
//! This crate holds the probes the JVM cannot perform. Kotlin reads `/proc` and `/sys` directly;
//! only the Vulkan driver query needs this crate, because Java has no FFI for `dlopen`/`dlsym`.

#![allow(non_snake_case)]

use jni::sys::jstring;

pub mod drivers;
pub mod macros;

jni_fn! {
    fn Java_com_rve_systemmonitor_utils_DeviceUtils_crateVersion(env) -> jstring {
        let version = env!("CARGO_PKG_VERSION");
        Ok(env.new_string(version)?.into_raw())
    }
}

jni_fn! {
    fn Java_com_rve_systemmonitor_utils_GpuUtils_vulkanInfo(env) -> jstring {
        let version = drivers::gpu::vulkan::get_vulkan_version();
        Ok(env.new_string(version)?.into_raw())
    }
}

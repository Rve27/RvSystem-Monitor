package com.rve.systemmonitor.utils

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val languageTag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    RUSSIAN("ru"),
    UKRAINIAN("uk"),
    CHINESE_SIMPLIFIED("zh-CN"),
    CHINESE_TRADITIONAL("zh-TW"),
    INDONESIAN("in"),
    JAVANESE("jv"),
    SUNDANESE("su"),
}

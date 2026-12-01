package com.rve.systemmonitor.utils

import java.util.Locale
import kotlinx.serialization.Serializable

@Serializable
enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F"),
    ;

    fun fromCelsius(celsius: Double): Double = when (this) {
        CELSIUS -> celsius
        FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
    }

    fun format(celsius: Double, decimals: Int = 1): String = String.format(Locale.US, "%.${decimals}f %s", fromCelsius(celsius), symbol)
}

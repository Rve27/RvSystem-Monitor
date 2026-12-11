package com.rve.systemmonitor.utils

import com.rve.systemmonitor.R
import org.junit.Assert.assertEquals
import org.junit.Test

class OSUtilsTest {

    @Test
    fun androidDessertNamesMapToTheirSdkVersions() {
        assertEquals(R.string.dessert_name_daifuku, OSUtils.getDessertNameRes(38))
        assertEquals(R.string.dessert_name_cinnamon_bun, OSUtils.getDessertNameRes(37))
        assertEquals(R.string.dessert_name_baklava, OSUtils.getDessertNameRes(36))
    }

    @Test
    fun unknownSdkVersionsHaveNoDessertName() {
        assertEquals(R.string.value_unknown, OSUtils.getDessertNameRes(39))
    }
}

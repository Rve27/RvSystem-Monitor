package com.rve.systemmonitor.utils

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import com.rve.systemmonitor.domain.model.AppSettings
import com.rve.systemmonitor.domain.model.BackupSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BlurEffectModeTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val legacyKey = booleanPreferencesKey("blur_effect_enabled")
    private val modeKey = SettingsPreferences.BLUR_EFFECT_MODE_KEY
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun modesHaveFullZeroAndHalfStrengthRadii() {
        assertEquals(1f, BlurEffectMode.ENABLED.radiusScale, 0f)
        assertEquals(0f, BlurEffectMode.DISABLED.radiusScale, 0f)
        assertEquals(0.5f, BlurEffectMode.REDUCED.radiusScale, 0f)
    }

    @Test
    fun newPreferencesDoNotNeedMigration() = runBlocking {
        assertFalse(BlurEffectModeMigration.shouldMigrate(emptyPreferences()))
    }

    @Test
    fun legacyPreferencesMigrateWithoutChangingNavigationBarBlur() = runBlocking {
        for (enabled in listOf(true, false)) {
            val preferences = preferencesOf(
                legacyKey to enabled,
                SettingsPreferences.NAV_BAR_BLUR_EFFECT_ENABLED_KEY to false,
            )
            assertTrue(BlurEffectModeMigration.shouldMigrate(preferences))

            val migrated = BlurEffectModeMigration.migrate(preferences)
            val expected = if (enabled) BlurEffectMode.ENABLED else BlurEffectMode.DISABLED
            assertEquals(expected.name, migrated[modeKey])
            assertNull(migrated[legacyKey])
            assertFalse(BlurEffectModeMigration.shouldMigrate(migrated))
            assertEquals(false, migrated[SettingsPreferences.NAV_BAR_BLUR_EFFECT_ENABLED_KEY])
        }
    }

    @Test
    fun migrationPreservesAnExplicitMode() = runBlocking {
        val preferences = preferencesOf(legacyKey to false, modeKey to BlurEffectMode.REDUCED.name)
        val migrated = BlurEffectModeMigration.migrate(preferences)

        assertEquals(BlurEffectMode.REDUCED.name, migrated[modeKey])
        assertNull(migrated[legacyKey])
    }

    @Test
    fun modesPersistAndReducedSurvivesDataStoreRecreation() = runBlocking {
        val file = temporaryFolder.root.resolve("blur.preferences_pb")
        val firstJob = SupervisorJob()
        val firstStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.IO + firstJob),
            produceFile = { file },
        )
        try {
            val modes = firstStore.getEnumFlow(modeKey, BlurEffectMode.ENABLED, BlurEffectMode::valueOf)
            assertEquals(BlurEffectMode.ENABLED, modes.first())
            for (mode in BlurEffectMode.entries) {
                firstStore.setEnum(modeKey, mode)
                assertEquals(mode, modes.first())
            }
            firstStore.setEnum(modeKey, BlurEffectMode.REDUCED)
        } finally {
            firstJob.cancelAndJoin()
        }

        val secondJob = SupervisorJob()
        val secondStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.IO + secondJob),
            produceFile = { file },
        )
        try {
            val modes = secondStore.getEnumFlow(modeKey, BlurEffectMode.ENABLED, BlurEffectMode::valueOf)
            assertEquals(BlurEffectMode.REDUCED, modes.first())
            secondStore.setValue(modeKey, "UNKNOWN")
            assertEquals(BlurEffectMode.ENABLED, modes.first())
        } finally {
            secondJob.cancelAndJoin()
        }
    }

    @Test
    fun allModesRoundTripThroughBackups() {
        for (mode in BlurEffectMode.entries) {
            val backup = BackupSettings(app = AppSettings(blurEffectMode = mode, navBarBlurEffectEnabled = false))
            val encoded = json.encodeToString(backup)
            val restored = json.decodeFromString<BackupSettings>(encoded)

            assertEquals(mode, restored.app.blurEffectMode)
            assertFalse(restored.app.navBarBlurEffectEnabled)
            val settings = json.parseToJsonElement(encoded).jsonObject.getValue("app").jsonObject
            assertFalse("blurEffectEnabled" in settings)
        }
    }

    @Test
    fun legacyBackupsPreserveEnabledAndDisabledChoices() {
        for (enabled in listOf(true, false)) {
            val backup = json.decodeFromString<BackupSettings>("""{"app":{"blurEffectEnabled":$enabled}}""")
            val expected = if (enabled) BlurEffectMode.ENABLED else BlurEffectMode.DISABLED
            assertEquals(expected, backup.app.blurEffectMode)
        }
    }

    @Test
    fun explicitBackupModeTakesPrecedenceOverLegacyFlag() {
        val backup = json.decodeFromString<BackupSettings>(
            """{"app":{"blurEffectEnabled":false,"blurEffectMode":"REDUCED"}}""",
        )
        assertEquals(BlurEffectMode.REDUCED, backup.app.blurEffectMode)
    }

    @Test
    fun backupsWithoutBlurSettingsDefaultToEnabled() {
        assertEquals(BlurEffectMode.ENABLED, json.decodeFromString<BackupSettings>("{}").app.blurEffectMode)
        assertEquals(BlurEffectMode.ENABLED, json.decodeFromString<BackupSettings>("""{"app":{}}""").app.blurEffectMode)
    }
}

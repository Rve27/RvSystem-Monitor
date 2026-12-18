package com.rve.systemmonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.BuildConfig
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.GitHubRelease
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.SectionHeader
import com.rve.systemmonitor.ui.components.UpdateDialog
import com.rve.systemmonitor.ui.components.haptic.hapticClickable
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.icons.ArrowForwardiOSRounded
import com.rve.systemmonitor.ui.icons.HomeStorageGearFilled
import com.rve.systemmonitor.ui.icons.UpdateRounded
import com.rve.systemmonitor.ui.viewmodel.UpdateUiState
import kotlinx.collections.immutable.persistentListOf

@Composable
fun DeveloperOptionsScreen(onNavigateBack: () -> Unit, onNavigateToSetup: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val backdrop = rememberLayerBackdrop()
    var testUpdateUiState by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.settings_developer_options),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .topProgressiveBlur()
                .layerBackdrop(backdrop),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "testing_header", contentType = "section_header") {
                SectionHeader(title = stringResource(R.string.label_testing))
            }

            item(key = "test_setup", contentType = "developer_option") {
                DeveloperOptionItem(
                    title = stringResource(R.string.settings_test_setup_flow),
                    description = stringResource(R.string.settings_test_setup_description),
                    icon = HomeStorageGearFilled,
                    onClick = onNavigateToSetup,
                )
            }

            if (BuildConfig.ENABLE_UPDATER) {
                item(key = "test_update", contentType = "developer_option") {
                    val title = stringResource(R.string.settings_test_update_dialog)
                    val description = stringResource(R.string.settings_test_update_description)

                    DeveloperOptionItem(
                        title = title,
                        description = description,
                        icon = UpdateRounded,
                        onClick = {
                            testUpdateUiState = UpdateUiState.UpdateAvailable(
                                GitHubRelease(
                                    tagName = "v${BuildConfig.VERSION_NAME}",
                                    name = title,
                                    body = description,
                                    assets = persistentListOf(),
                                ),
                            )
                        },
                    )
                }
            }
        }
    }

    if (BuildConfig.ENABLE_UPDATER) {
        UpdateDialog(
            uiState = testUpdateUiState,
            onDownload = { testUpdateUiState = UpdateUiState.Downloading(progress = 0.5f) },
            onCancelDownload = { testUpdateUiState = UpdateUiState.Idle },
            onDismiss = { testUpdateUiState = UpdateUiState.Idle },
            onPauseUpdates = { testUpdateUiState = UpdateUiState.Idle },
        )
    }
}

@Composable
private fun DeveloperOptionItem(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hapticClickable(role = Role.Button, onClick = onClick)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = ArrowForwardiOSRounded,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

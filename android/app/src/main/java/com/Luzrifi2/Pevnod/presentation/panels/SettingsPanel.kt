package com.Luzrifi2.Pevnod.presentation.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.theme.AccentPrimary
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.BgDeep
import com.Luzrifi2.Pevnod.core.theme.SurfaceAlt
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.core.theme.TextSecondary
import com.Luzrifi2.Pevnod.core.ui.HudPanel
import com.Luzrifi2.Pevnod.core.ui.ScreenHeader
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.SecondaryButton
import com.Luzrifi2.Pevnod.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()
    var confirmVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settingsViewModel.resetEvents.collect {
            confirmVisible = false
            onMenu()
        }
    }

    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.93f),
            SurfaceAlt.copy(alpha = 0.7f),
            BgDeep.copy(alpha = 0.95f)
        )
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ScreenHeader(titleRes = R.string.settings_title, onMenu = onMenu)

        Spacer(modifier = Modifier.height(16.dp))
        SettingRow(
            labelRes = R.string.setting_trace_assist,
            captionRes = R.string.setting_trace_assist_value,
            valueText = if (state.traceAssist) {
                stringResource(R.string.setting_on)
            } else {
                stringResource(R.string.setting_off)
            },
            accent = AccentSecondary,
            onToggle = { settingsViewModel.toggleTraceAssist() }
        )

        Spacer(modifier = Modifier.height(12.dp))
        SettingRow(
            labelRes = R.string.setting_cascade_speed,
            captionRes = null,
            valueText = if (state.fastCascade) {
                stringResource(R.string.speed_fast)
            } else {
                stringResource(R.string.speed_normal)
            },
            accent = AccentSecondary,
            onToggle = { settingsViewModel.toggleCascadeSpeed() }
        )

        Spacer(modifier = Modifier.height(12.dp))
        SettingRow(
            labelRes = R.string.setting_contrast,
            captionRes = null,
            valueText = if (state.highContrast) {
                stringResource(R.string.setting_on)
            } else {
                stringResource(R.string.setting_off)
            },
            accent = AccentSecondary,
            onToggle = { settingsViewModel.toggleHighContrast() }
        )

        Spacer(modifier = Modifier.weight(1f))
        SecondaryButton(
            text = stringResource(R.string.setting_reset),
            onClick = { confirmVisible = true },
            accent = AccentPrimary,
            height = 56.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (confirmVisible) {
        ConfirmResetDialog(
            onConfirm = { settingsViewModel.resetProgress() },
            onDismiss = { confirmVisible = false }
        )
    }
}

@Composable
private fun SettingRow(
    labelRes: Int,
    captionRes: Int?,
    valueText: String,
    accent: Color,
    onToggle: () -> Unit
) {
    HudPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .semantics { stateDescription = valueText },
        accent = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (captionRes != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(captionRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            SecondaryButton(
                text = valueText,
                onClick = onToggle,
                accent = accent,
                height = 48.dp,
                modifier = Modifier.width(120.dp)
            )
        }
    }
}

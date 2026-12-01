package com.Luzrifi2.Pevnod.presentation.panels

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.BgDeep
import com.Luzrifi2.Pevnod.core.theme.MonoMedium
import com.Luzrifi2.Pevnod.core.theme.SurfaceAlt
import com.Luzrifi2.Pevnod.core.theme.TextMuted
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.core.ui.HudPanel
import com.Luzrifi2.Pevnod.core.ui.ScreenHeader
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.SecondaryButton
import com.Luzrifi2.Pevnod.domain.model.CoreSkin

@Composable
fun CollectionPanel(onMenu: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = ServiceLocator.factory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        collectionViewModel.refresh()
    }

    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.93f),
            SurfaceAlt.copy(alpha = 0.68f),
            BgDeep.copy(alpha = 0.95f)
        )
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ScreenHeader(titleRes = R.string.collection_title, onMenu = onMenu)
        Spacer(modifier = Modifier.height(12.dp))
        if (state.owned.size <= 1) {
            Text(
                text = stringResource(R.string.collection_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        val rows = state.cores.chunked(2)
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rows) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (core in row) {
                        CoreCard(
                            core = core,
                            owned = state.owned.contains(core.id),
                            equipped = state.equipped == core.id,
                            affordable = collectionViewModel.affordable(core),
                            onSelect = { collectionViewModel.select(core) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun CoreCard(
    core: CoreSkin,
    owned: Boolean,
    equipped: Boolean,
    affordable: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = Color(core.tint)
    val equippedLabel = stringResource(R.string.sd_equipped)
    val lockedLabel = stringResource(R.string.sd_locked)
    val availableLabel = stringResource(R.string.sd_available)
    HudPanel(
        modifier = modifier
            .height(176.dp)
            .semantics {
                stateDescription = when {
                    equipped -> equippedLabel
                    owned -> availableLabel
                    else -> lockedLabel
                }
            },
        accent = tint
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_core),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(core.nameRes),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (owned) {
                SecondaryButton(
                    text = if (equipped) {
                        stringResource(R.string.core_equipped)
                    } else {
                        stringResource(R.string.core_equip)
                    },
                    onClick = onSelect,
                    enabled = !equipped,
                    accent = tint,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = stringResource(R.string.core_lock, core.starCost, core.fluxCost),
                    style = MonoMedium,
                    color = if (affordable) AccentSecondary else TextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                SecondaryButton(
                    text = stringResource(R.string.core_equip),
                    onClick = onSelect,
                    enabled = affordable,
                    accent = tint,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

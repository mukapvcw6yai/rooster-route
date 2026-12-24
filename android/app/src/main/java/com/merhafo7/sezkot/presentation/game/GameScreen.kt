package com.merhafo7.sezkot.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.core.di.ServiceLocator
import com.merhafo7.sezkot.core.theme.DangerRed
import com.merhafo7.sezkot.core.theme.Sage
import com.merhafo7.sezkot.core.theme.Terracotta
import com.merhafo7.sezkot.core.theme.TextPrimary
import com.merhafo7.sezkot.core.theme.TextSecondary
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.core.ui.PrimaryButton
import com.merhafo7.sezkot.core.ui.ScreenBackdrop
import com.merhafo7.sezkot.core.ui.SecondaryButton
import com.merhafo7.sezkot.core.ui.StatCard
import com.merhafo7.sezkot.domain.model.RoundSummary
import com.merhafo7.sezkot.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    level: Int,
    attempt: Int,
    onMenu: () -> Unit,
    onGameOver: (RoundSummary) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(level, attempt) {
        gameViewModel.prepare(level, attempt)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.summary)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pauseRound() }
    }

    ScreenBackdrop(
        overlay = Brush.verticalGradient(
            listOf(Color(0xE6FAF5EC), Color(0xF2E8DDC4))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                level = state.level,
                onMenu = onMenu,
                onPause = gameViewModel::openPause
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.plotting) {
                        Text(
                            text = stringResource(R.string.plotting),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        RouteBoard(
                            state = state,
                            onTileTap = gameViewModel::onTileTap,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(state.hintRes ?: R.string.game_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.hintRes != null) DangerRed else TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            StatStrip(state = state)
            GameControls(
                state = state,
                onUndo = gameViewModel::undo,
                onClear = gameViewModel::clearRoute,
                onGo = gameViewModel::commit
            )
        }
    }

    if (state.paused) {
        PauseDialog(
            onResume = gameViewModel::closePause,
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameHeader(level: Int, onMenu: () -> Unit, onPause: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color(0x99F2EAD8))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SecondaryButton(
            text = stringResource(R.string.menu),
            onClick = onMenu,
            iconRes = R.drawable.icon_home,
            tintIcon = false,
            height = 48.dp
        )
        Text(
            text = stringResource(R.string.route_label, level),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        SecondaryButton(
            text = stringResource(R.string.pause),
            onClick = onPause,
            iconRes = R.drawable.icon_pause,
            tintIcon = false,
            height = 48.dp
        )
    }
}

@Composable
private fun StatStrip(state: GameUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xCCF2EAD8))
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            caption = stringResource(R.string.stat_sacks),
            value = stringResource(
                R.string.value_fraction,
                state.sacksCollected,
                GameConfig.SACK_TARGET
            ),
            accent = Terracotta,
            modifier = Modifier.weight(1f),
            live = true
        )
        StatCard(
            caption = stringResource(R.string.stat_stride),
            value = stringResource(
                R.string.value_fraction,
                state.strideUsed,
                state.strideBudget
            ),
            accent = Sage,
            modifier = Modifier.weight(1f),
            live = true
        )
        StatCard(
            caption = stringResource(R.string.stat_gates),
            value = state.gatesLeft.toString(),
            accent = WoodMud,
            modifier = Modifier.weight(1f),
            live = true
        )
    }
}

@Composable
private fun GameControls(
    state: GameUiState,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onGo: () -> Unit
) {
    val routeDrawn = state.route.isNotEmpty()
    val goState = stringResource(
        if (routeDrawn) R.string.state_commit else R.string.state_hold
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xE6FAF5EC))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.undo),
                onClick = onUndo,
                iconRes = R.drawable.ic_undo,
                enabled = routeDrawn && state.interactive,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(R.string.clear),
                onClick = onClear,
                iconRes = R.drawable.ic_clear,
                enabled = routeDrawn && state.interactive,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        PrimaryButton(
            text = stringResource(R.string.go),
            onClick = onGo,
            iconRes = R.drawable.ic_boot,
            enabled = state.interactive,
            height = 60.dp,
            startColor = Terracotta,
            endColor = Color(0xFFB9603A),
            shadowColor = Color(0x55D97B4D),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { stateDescription = goState }
        )
    }
}

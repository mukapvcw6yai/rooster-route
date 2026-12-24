package com.merhafo7.sezkot.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.di.ServiceLocator
import com.merhafo7.sezkot.core.theme.BorderSoft
import com.merhafo7.sezkot.core.theme.Sage
import com.merhafo7.sezkot.core.theme.Terracotta
import com.merhafo7.sezkot.core.theme.TextMuted
import com.merhafo7.sezkot.core.theme.TextPrimary
import com.merhafo7.sezkot.core.theme.TextSecondary
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.core.ui.PrimaryButton
import com.merhafo7.sezkot.core.ui.ScreenBackdrop
import com.merhafo7.sezkot.core.ui.SecondaryButton
import com.merhafo7.sezkot.core.ui.StatCard
import com.merhafo7.sezkot.core.ui.ToggleChip

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onHowTo: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = { onPlay(state.routesUnlocked) },
        onLevels = onLevels,
        onHowTo = onHowTo,
        onToggleForecast = menuViewModel::toggleForecast,
        onToggleMarkers = menuViewModel::toggleMarkers
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onHowTo: () -> Unit,
    onToggleForecast: () -> Unit,
    onToggleMarkers: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }

    ScreenBackdrop(
        overlay = Brush.verticalGradient(
            0f to Color(0x1A3B2F26),
            0.45f to Color.Transparent,
            1f to Color(0xCCFAF5EC)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            HeroLogo(
                visible = entered,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            AnimatedVisibility(
                visible = entered,
                enter = slideInVertically(tween(380)) { it / 3 } + fadeIn(tween(380))
            ) {
                MenuSheet(
                    state = state,
                    onPlay = onPlay,
                    onLevels = onLevels,
                    onHowTo = onHowTo,
                    onToggleForecast = onToggleForecast,
                    onToggleMarkers = onToggleMarkers
                )
            }
        }
    }
}

@Composable
private fun HeroLogo(visible: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(tween(420)) { -it / 5 } + fadeIn(tween(420))
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(132.dp)
            )
        }
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onHowTo: () -> Unit,
    onToggleForecast: () -> Unit,
    onToggleMarkers: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = Color(0xF2FAF5EC),
        border = BorderStroke(1.dp, BorderSoft),
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.35f)
                    .height(4.dp)
                    .background(Color(0x55D97B4D), RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.menu_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.menu_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (state.showStatRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.bestScore > 0) {
                        StatCard(
                            caption = stringResource(R.string.stat_best),
                            value = state.bestScore.toString(),
                            accent = Terracotta,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (state.routesWon > 0) {
                        StatCard(
                            caption = stringResource(R.string.stat_won),
                            value = state.routesWon.toString(),
                            accent = Sage,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (state.routesUnlocked > 1) {
                        StatCard(
                            caption = stringResource(R.string.stat_farm),
                            value = stringResource(
                                R.string.value_fraction,
                                state.routesUnlocked,
                                state.totalRoutes
                            ),
                            accent = WoodMud,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.menu_first_run),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToggleChip(
                    label = stringResource(
                        if (state.forecastEnabled) R.string.chip_forecast_on
                        else R.string.chip_forecast_off
                    ),
                    checked = state.forecastEnabled,
                    state = stringResource(
                        if (state.forecastEnabled) R.string.state_on else R.string.state_off
                    ),
                    onToggle = onToggleForecast,
                    modifier = Modifier.weight(1f)
                )
                ToggleChip(
                    label = stringResource(
                        if (state.markersEnabled) R.string.chip_markers_on
                        else R.string.chip_markers_off
                    ),
                    checked = state.markersEnabled,
                    state = stringResource(
                        if (state.markersEnabled) R.string.state_on else R.string.state_off
                    ),
                    onToggle = onToggleMarkers,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = onPlay,
                iconRes = R.drawable.ic_play,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.levels),
                    onClick = onLevels,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.how_to_play),
                    onClick = onHowTo,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.age_notice),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

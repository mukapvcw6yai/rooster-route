package com.merhafo7.sezkot.presentation.gameover

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import com.merhafo7.sezkot.core.theme.Sage
import com.merhafo7.sezkot.core.theme.Terracotta
import com.merhafo7.sezkot.core.theme.TextOnAccent
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.core.ui.GlassPlate
import com.merhafo7.sezkot.core.ui.PrimaryButton
import com.merhafo7.sezkot.core.ui.ScreenBackdrop
import com.merhafo7.sezkot.core.ui.SecondaryButton
import com.merhafo7.sezkot.core.ui.StatCard
import com.merhafo7.sezkot.domain.model.RoundOutcome
import com.merhafo7.sezkot.domain.model.RoundSummary

@Composable
fun GameOverScreen(
    summary: RoundSummary,
    onPlayAgain: () -> Unit,
    onNextRoute: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(summary) {
        gameOverViewModel.load(summary)
    }

    var counted by remember { mutableStateOf(false) }
    LaunchedEffect(summary) {
        counted = true
    }
    val shownScore by animateIntAsState(
        targetValue = if (counted) summary.score else 0,
        animationSpec = tween(durationMillis = 700),
        label = "scoreCount"
    )

    val won = summary.outcome == RoundOutcome.ESCAPED
    val headline = when (summary.outcome) {
        RoundOutcome.ESCAPED -> R.string.over_win
        RoundOutcome.CAUGHT_TRACTOR -> R.string.over_tractor
        RoundOutcome.CAUGHT_DOG -> R.string.over_dog
        RoundOutcome.GATES_CLOSED -> R.string.over_gates
        RoundOutcome.SHORT_OF_FEED -> R.string.over_short
    }
    val heroArt = when (summary.outcome) {
        RoundOutcome.ESCAPED -> R.drawable.sprite_5
        RoundOutcome.CAUGHT_TRACTOR -> R.drawable.sprite_2
        RoundOutcome.CAUGHT_DOG -> R.drawable.sprite_3
        else -> R.drawable.sprite_4
    }

    ScreenBackdrop(
        overlay = if (won) {
            Brush.verticalGradient(listOf(Color(0xD93B2F26), Color(0x997FA46B)))
        } else {
            Brush.verticalGradient(listOf(Color(0xE63B2F26), Color(0x99A6462F)))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(heroArt),
                contentDescription = stringResource(headline),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(if (won) 128.dp else 112.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(headline),
                style = MaterialTheme.typography.headlineMedium,
                color = TextOnAccent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            StarRow(stars = summary.stars)
            Spacer(modifier = Modifier.height(18.dp))
            GlassPlate(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        caption = stringResource(R.string.stat_score),
                        value = shownScore.toString(),
                        accent = Terracotta,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        caption = stringResource(R.string.stat_turns),
                        value = stringResource(
                            R.string.value_fraction,
                            summary.turnsUsed,
                            summary.turnsAllowed
                        ),
                        accent = Sage,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        caption = stringResource(R.string.stat_sacks),
                        value = stringResource(R.string.value_fraction, summary.sacks, 3),
                        accent = WoodMud,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.best_score_line, state.bestScore),
                style = MaterialTheme.typography.bodySmall,
                color = TextOnAccent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                iconRes = R.drawable.ic_replay,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (summary.nextRouteUnlocked) {
                    SecondaryButton(
                        text = stringResource(R.string.next_route),
                        onClick = onNextRoute,
                        modifier = Modifier.weight(1f)
                    )
                }
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onMenu,
                    iconRes = R.drawable.icon_home,
                    tintIcon = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StarRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (index in 1..3) {
            Box {
                Text(
                    text = stringResource(R.string.star_glyph),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (index <= stars) {
                        Terracotta
                    } else {
                        Terracotta.copy(alpha = 0.22f)
                    }
                )
            }
        }
    }
}

package com.merhafo7.sezkot.presentation.levels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.di.ServiceLocator
import com.merhafo7.sezkot.core.theme.SurfaceCream
import com.merhafo7.sezkot.core.theme.Terracotta
import com.merhafo7.sezkot.core.theme.TextMuted
import com.merhafo7.sezkot.core.theme.TextOnAccent
import com.merhafo7.sezkot.core.theme.TextPrimary
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.core.ui.ScreenBackdrop
import com.merhafo7.sezkot.core.ui.ScreenHeader
import com.merhafo7.sezkot.core.ui.SecondaryButton
import com.merhafo7.sezkot.domain.model.RouteProgress

@Composable
fun LevelSelectPanel(
    onBack: () -> Unit,
    onLevel: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val levelViewModel: LevelSelectViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val routes by levelViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        levelViewModel.refresh()
    }

    ScreenBackdrop(
        overlay = Brush.verticalGradient(
            listOf(Color(0xF2FAF5EC), Color(0xE6E8DDC4), Color(0xF2FAF5EC))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.levels_title),
                backLabel = stringResource(R.string.back),
                onBack = onBack,
                backIconRes = R.drawable.ic_back
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                routes.chunked(3).forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        chunk.forEach { route ->
                            RoutePlate(
                                route = route,
                                onClick = { onLevel(route.level) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        for (filler in chunk.size until 3) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                iconRes = R.drawable.icon_home,
                tintIcon = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun RoutePlate(
    route: RouteProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lockedLabel = stringResource(R.string.locked)
    val openLabel = stringResource(R.string.state_open)
    Surface(
        onClick = onClick,
        enabled = route.unlocked,
        modifier = modifier
            .aspectRatio(1f)
            .semantics { stateDescription = if (route.unlocked) openLabel else lockedLabel },
        shape = RoundedCornerShape(12.dp),
        color = if (route.unlocked) SurfaceCream else WoodMud,
        border = BorderStroke(2.dp, if (route.unlocked) WoodMud else Color(0xFF6B4F38)),
        shadowElevation = if (route.unlocked) 6.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (route.unlocked) {
                    Text(
                        text = route.level.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (index in 1..3) {
                            Text(
                                text = stringResource(R.string.star_glyph),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (index <= route.stars) {
                                    Terracotta
                                } else {
                                    Terracotta.copy(alpha = 0.22f)
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (route.bestTurns > 0) {
                            stringResource(R.string.best_turns, route.bestTurns)
                        } else {
                            stringResource(R.string.route_new)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = TextOnAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lockedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextOnAccent
                    )
                }
            }
        }
    }
}

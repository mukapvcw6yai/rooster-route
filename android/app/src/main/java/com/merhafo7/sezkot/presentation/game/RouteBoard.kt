package com.merhafo7.sezkot.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.config.GameConfig
import com.merhafo7.sezkot.core.theme.DangerRed
import com.merhafo7.sezkot.core.theme.Terracotta
import com.merhafo7.sezkot.core.theme.TextOnAccent
import com.merhafo7.sezkot.core.theme.TraySand
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.domain.model.Grid
import com.merhafo7.sezkot.domain.model.ThreatKind
import com.merhafo7.sezkot.domain.model.TileKind
import kotlin.math.sin

private const val BOARD_FRAME_DP = 8

@Composable
fun RouteBoard(
    state: GameUiState,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val frame = BOARD_FRAME_DP.dp
        val widthBudget = minOf(maxWidth - 16.dp, 380.dp)
        val heightBudget = maxHeight - 8.dp
        val byWidth = ((widthBudget - frame * 2).value / GameConfig.COLS).toInt()
        val byHeight = ((heightBudget - frame * 2).value / GameConfig.ROWS).toInt()
        val tile = minOf(byWidth, byHeight).coerceAtLeast(30).dp
        val boardWidth = tile * GameConfig.COLS + frame * 2
        val boardHeight = tile * GameConfig.ROWS + frame * 2

        val shake = remember { Animatable(0f) }
        LaunchedEffect(state.rejectedTick) {
            if (state.rejectedTick > 0) {
                shake.snapTo(0f)
                shake.animateTo(1f, tween(durationMillis = 200))
            }
        }
        val shakeOffset = sin(shake.value * 12f) * 4f * (1f - shake.value)

        Surface(
            modifier = Modifier.size(width = boardWidth, height = boardHeight),
            shape = RoundedCornerShape(14.dp),
            color = TraySand,
            border = BorderStroke(2.dp, WoodMud),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .padding(frame)
                    .clipToBounds()
            ) {
                Column {
                    for (row in 0 until GameConfig.ROWS) {
                        Row {
                            for (col in 0 until GameConfig.COLS) {
                                val cell = Grid.index(col, row)
                                BoardCell(
                                    state = state,
                                    cell = cell,
                                    tile = tile,
                                    shakeOffset = if (state.rejectedTile == cell) shakeOffset else 0f,
                                    onTileTap = onTileTap
                                )
                            }
                        }
                    }
                }
                BoardOverlay(state = state, tile = tile)
                BoardLabels(state = state, tile = tile)
                BoardPieces(state = state, tile = tile)
            }
        }
    }
}

@Composable
private fun BoardCell(
    state: GameUiState,
    cell: Int,
    tile: Dp,
    shakeOffset: Float,
    onTileTap: (Int) -> Unit
) {
    val kind = if (state.kinds.isEmpty()) TileKind.FIELD else state.kinds[cell]
    RouteTile(
        kind = kind,
        gateOpen = state.gateOpen,
        modifier = Modifier
            .size(tile)
            .graphicsLayer { translationX = shakeOffset }
            .clickable(enabled = state.interactive) { onTileTap(cell) }
    )
}

@Composable
private fun BoardOverlay(state: GameUiState, tile: Dp) {
    Canvas(modifier = Modifier.size(tile * GameConfig.COLS, tile * GameConfig.ROWS)) {
        val unit = tile.toPx()
        fun centre(cell: Int) = Offset(
            (Grid.col(cell) + 0.5f) * unit,
            (Grid.row(cell) + 0.5f) * unit
        )

        if (state.forecastEnabled) {
            state.threats.keys.forEach { cell ->
                drawRoundRect(
                    color = DangerRed.copy(alpha = 0.55f),
                    topLeft = Offset(Grid.col(cell) * unit + 3f, Grid.row(cell) * unit + 3f),
                    size = Size(unit - 6f, unit - 6f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(5.dp.toPx(), 4.dp.toPx())
                        )
                    )
                )
            }
        }

        var previous = state.rooster
        state.route.forEach { cell ->
            drawLine(
                color = Terracotta,
                start = centre(previous),
                end = centre(cell),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            previous = cell
        }
        state.route.forEach { cell ->
            drawCircle(Terracotta, 10.dp.toPx() / 2f, centre(cell))
        }
        state.route.lastOrNull()?.let { cell ->
            drawCircle(
                color = Terracotta,
                radius = unit * 0.42f,
                center = centre(cell),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        state.flashedCell?.let { cell ->
            drawRoundRect(
                color = DangerRed,
                topLeft = Offset(Grid.col(cell) * unit + 2f, Grid.row(cell) * unit + 2f),
                size = Size(unit - 4f, unit - 4f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

@Composable
private fun BoardLabels(state: GameUiState, tile: Dp) {
    Box(modifier = Modifier.size(tile * GameConfig.COLS, tile * GameConfig.ROWS)) {
        state.route.forEachIndexed { index, cell ->
            key(index, cell) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextOnAccent,
                    modifier = Modifier.offset(
                        x = tile * Grid.col(cell) + tile / 2 - 5.dp,
                        y = tile * Grid.row(cell) + tile / 2 - 8.dp
                    )
                )
            }
        }
        if (state.forecastEnabled && state.markersEnabled) {
            state.threats.forEach { entry ->
                key(entry.key) {
                    Text(
                        text = stringResource(
                            if (entry.value == ThreatKind.TRACTOR) {
                                R.string.marker_tractor
                            } else {
                                R.string.marker_dog
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = DangerRed,
                        modifier = Modifier.offset(
                            x = tile * Grid.col(entry.key) + 4.dp,
                            y = tile * Grid.row(entry.key) + 2.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardPieces(state: GameUiState, tile: Dp) {
    val board = state.board ?: return
    Box(modifier = Modifier.size(tile * GameConfig.COLS, tile * GameConfig.ROWS)) {
        PieceImage(
            drawableRes = R.drawable.sprite_5,
            description = stringResource(R.string.cd_coop),
            cell = board.coop,
            tile = tile,
            fraction = 0.98f,
            animated = false,
            facesLeft = false
        )
        state.remainingSacks.forEach { cell ->
            key(cell) {
                PieceImage(
                    drawableRes = R.drawable.sprite_4,
                    description = stringResource(R.string.cd_sack),
                    cell = cell,
                    tile = tile,
                    fraction = 0.60f,
                    animated = false,
                    facesLeft = false
                )
            }
        }
        state.tractors.forEachIndexed { index, tractor ->
            key(index) {
                PieceImage(
                    drawableRes = R.drawable.sprite_2,
                    description = stringResource(R.string.cd_tractor),
                    cell = tractor.cell,
                    tile = tile,
                    fraction = 0.90f,
                    animated = true,
                    facesLeft = tractor.facingLeft
                )
            }
        }
        state.dogs.forEachIndexed { index, dog ->
            key(index) {
                PieceImage(
                    drawableRes = R.drawable.sprite_3,
                    description = stringResource(R.string.cd_dog),
                    cell = dog.cell,
                    tile = tile,
                    fraction = 0.86f,
                    animated = true,
                    facesLeft = Grid.col(state.rooster) < Grid.col(dog.cell)
                )
            }
        }
        PieceImage(
            drawableRes = R.drawable.sprite_1,
            description = stringResource(R.string.cd_rooster),
            cell = state.rooster,
            tile = tile,
            fraction = 0.86f,
            animated = true,
            facesLeft = state.roosterFacesLeft
        )
    }
}

@Composable
private fun PieceImage(
    drawableRes: Int,
    description: String,
    cell: Int,
    tile: Dp,
    fraction: Float,
    animated: Boolean,
    facesLeft: Boolean
) {
    val pieceSize = tile * fraction
    val inset = (tile - pieceSize) / 2
    val targetX = tile * Grid.col(cell) + inset
    val targetY = tile * Grid.row(cell) + inset
    val x by animateDpAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "pieceX"
    )
    val y by animateDpAsState(
        targetValue = targetY,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "pieceY"
    )
    Image(
        painter = painterResource(drawableRes),
        contentDescription = description,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset(x = if (animated) x else targetX, y = if (animated) y else targetY)
            .size(pieceSize)
            .graphicsLayer { scaleX = if (facesLeft) -1f else 1f }
    )
}

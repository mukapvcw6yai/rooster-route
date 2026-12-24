package com.merhafo7.sezkot.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.core.theme.FieldFace
import com.merhafo7.sezkot.core.theme.FieldLine
import com.merhafo7.sezkot.core.theme.GateShut
import com.merhafo7.sezkot.core.theme.HayGold
import com.merhafo7.sezkot.core.theme.HayStroke
import com.merhafo7.sezkot.core.theme.Sage
import com.merhafo7.sezkot.core.theme.WoodDark
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.domain.model.TileKind

@Composable
fun RouteTile(
    kind: TileKind,
    gateOpen: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        val inset = 1.dp.toPx()
        val body = Size(w - inset * 2, h - inset * 2)
        val origin = Offset(inset, inset)

        when (kind) {
            TileKind.FENCE -> {
                drawRoundRect(WoodMud, origin, body, radius)
                drawRoundRect(
                    color = Color(0xFFA98059),
                    topLeft = Offset(inset + 2.dp.toPx(), inset + 2.dp.toPx()),
                    size = Size(body.width - 4.dp.toPx(), 4.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawRoundRect(
                    color = WoodDark,
                    topLeft = origin,
                    size = body,
                    cornerRadius = radius,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            TileKind.MUD -> {
                drawRoundRect(Color(0xFFB99B7A), origin, body, radius)
                val speckle = 3.dp.toPx() / 2f
                drawCircle(WoodMud, speckle, Offset(w * 0.30f, h * 0.35f))
                drawCircle(WoodMud, speckle, Offset(w * 0.62f, h * 0.52f))
                drawCircle(WoodMud, speckle, Offset(w * 0.42f, h * 0.72f))
                drawRoundRect(
                    color = WoodMud.copy(alpha = 0.45f),
                    topLeft = origin,
                    size = body,
                    cornerRadius = radius,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            TileKind.HAY -> {
                drawRoundRect(HayGold, origin, body, radius)
                drawLine(
                    color = HayStroke,
                    start = Offset(w * 0.22f, h * 0.68f),
                    end = Offset(w * 0.70f, h * 0.28f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = HayStroke,
                    start = Offset(w * 0.30f, h * 0.80f),
                    end = Offset(w * 0.80f, h * 0.42f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            TileKind.GATE -> {
                if (gateOpen) {
                    drawRoundRect(Sage.copy(alpha = 0.20f), origin, body, radius)
                    drawRoundRect(
                        color = Sage,
                        topLeft = origin,
                        size = body,
                        cornerRadius = radius,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                            )
                        )
                    )
                } else {
                    drawRoundRect(GateShut.copy(alpha = 0.18f), origin, body, radius)
                    drawRoundRect(
                        color = GateShut,
                        topLeft = origin,
                        size = body,
                        cornerRadius = radius,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawLine(
                        color = GateShut,
                        start = Offset(w * 0.22f, h * 0.5f),
                        end = Offset(w * 0.78f, h * 0.5f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            else -> {
                drawRoundRect(FieldFace, origin, body, radius)
                drawRoundRect(
                    color = FieldLine,
                    topLeft = origin,
                    size = body,
                    cornerRadius = radius,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}

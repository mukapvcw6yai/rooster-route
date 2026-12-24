package com.merhafo7.sezkot.presentation.howto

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.theme.FieldFace
import com.merhafo7.sezkot.core.theme.FieldLine
import com.merhafo7.sezkot.core.theme.GateShut
import com.merhafo7.sezkot.core.theme.HayGold
import com.merhafo7.sezkot.core.theme.HayStroke
import com.merhafo7.sezkot.core.theme.Sage
import com.merhafo7.sezkot.core.theme.TextOnAccent
import com.merhafo7.sezkot.core.theme.TextPrimary
import com.merhafo7.sezkot.core.theme.TextSecondary
import com.merhafo7.sezkot.core.theme.WoodDark
import com.merhafo7.sezkot.core.theme.WoodMud
import com.merhafo7.sezkot.core.ui.GlassPlate
import com.merhafo7.sezkot.core.ui.LegendSwatch
import com.merhafo7.sezkot.core.ui.ScreenBackdrop
import com.merhafo7.sezkot.core.ui.ScreenHeader
import com.merhafo7.sezkot.core.ui.SecondaryButton

@Composable
fun HowToPlayPanel(onBack: () -> Unit, onMenu: () -> Unit) {
    ScreenBackdrop(
        overlay = Brush.verticalGradient(
            listOf(Color(0xF2E8DDC4), Color(0xE6FAF5EC), Color(0xF2E8DDC4))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.howto_title),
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val rules = listOf(
                    R.string.rule_1,
                    R.string.rule_2,
                    R.string.rule_3,
                    R.string.rule_4,
                    R.string.rule_5
                )
                rules.forEachIndexed { index, resId ->
                    RulePlate(step = index + 1, textRes = resId)
                }
                Spacer(modifier = Modifier.height(4.dp))
                GlassPlate(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegendSwatch(
                            fill = FieldFace,
                            borderColor = FieldLine,
                            caption = stringResource(R.string.legend_field)
                        )
                        LegendSwatch(
                            fill = Color(0xFFB99B7A),
                            borderColor = WoodMud,
                            caption = stringResource(R.string.legend_mud)
                        )
                        LegendSwatch(
                            fill = HayGold,
                            borderColor = HayStroke,
                            caption = stringResource(R.string.legend_hay)
                        )
                        LegendSwatch(
                            fill = Sage.copy(alpha = 0.20f),
                            borderColor = Sage,
                            caption = stringResource(R.string.legend_gate)
                        )
                        LegendSwatch(
                            fill = WoodMud,
                            borderColor = WoodDark,
                            caption = stringResource(R.string.legend_fence)
                        )
                        PieceRow(
                            drawableRes = R.drawable.sprite_2,
                            caption = stringResource(R.string.legend_tractor)
                        )
                        PieceRow(
                            drawableRes = R.drawable.sprite_3,
                            caption = stringResource(R.string.legend_dog)
                        )
                        PieceRow(
                            drawableRes = R.drawable.sprite_1,
                            caption = stringResource(R.string.legend_rooster)
                        )
                        PieceRow(
                            drawableRes = R.drawable.sprite_4,
                            caption = stringResource(R.string.legend_sack)
                        )
                        PieceRow(
                            drawableRes = R.drawable.sprite_5,
                            caption = stringResource(R.string.legend_coop)
                        )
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
private fun RulePlate(step: Int, textRes: Int) {
    GlassPlate(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = Sage
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = step.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextOnAccent
                    )
                }
            }
            Text(
                text = stringResource(textRes),
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun PieceRow(drawableRes: Int, caption: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

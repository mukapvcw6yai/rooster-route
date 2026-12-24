package com.merhafo7.sezkot.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.core.theme.SurfaceCream
import com.merhafo7.sezkot.core.theme.TextMuted

@Composable
fun StatCard(
    caption: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    live: Boolean = false
) {
    Surface(
        modifier = modifier.semantics {
            if (live) liveRegion = LiveRegionMode.Polite
        },
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCream,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color = accent, shape = CircleShape)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

package com.merhafo7.sezkot.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.core.theme.TextSecondary

@Composable
fun LegendSwatch(
    fill: Color,
    borderColor: Color,
    caption: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(fill, RoundedCornerShape(6.dp))
                .border(BorderStroke(2.dp, borderColor), RoundedCornerShape(6.dp))
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

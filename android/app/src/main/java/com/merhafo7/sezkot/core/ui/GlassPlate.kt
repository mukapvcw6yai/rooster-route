package com.merhafo7.sezkot.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.core.theme.BorderSoft

@Composable
fun GlassPlate(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    face: Color = Color(0xEBF2EAD8),
    borderColor: Color = BorderSoft,
    elevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        color = face,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = elevation
    ) {
        Box(content = content)
    }
}

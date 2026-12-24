package com.merhafo7.sezkot.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.core.theme.BorderSoft
import com.merhafo7.sezkot.core.theme.Sage
import com.merhafo7.sezkot.core.theme.TextMuted
import com.merhafo7.sezkot.core.theme.TextPrimary

@Composable
fun ToggleChip(
    label: String,
    checked: Boolean,
    state: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fill by animateColorAsState(
        targetValue = if (checked) Color(0x1A7FA46B) else Color.Transparent,
        animationSpec = tween(240),
        label = "chipFill"
    )
    Surface(
        onClick = onToggle,
        modifier = modifier
            .height(44.dp)
            .semantics { stateDescription = state },
        shape = RoundedCornerShape(12.dp),
        color = fill,
        border = BorderStroke(if (checked) 1.5.dp else 1.dp, if (checked) Sage else BorderSoft)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (checked) TextPrimary else TextMuted
            )
        }
    }
}

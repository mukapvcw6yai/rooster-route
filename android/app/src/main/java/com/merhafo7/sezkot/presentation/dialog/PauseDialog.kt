package com.merhafo7.sezkot.presentation.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.merhafo7.sezkot.R
import com.merhafo7.sezkot.core.theme.SurfaceCream
import com.merhafo7.sezkot.core.theme.TextPrimary
import com.merhafo7.sezkot.core.theme.TextSecondary
import com.merhafo7.sezkot.core.ui.PrimaryButton
import com.merhafo7.sezkot.core.ui.SecondaryButton

@Composable
fun PauseDialog(onResume: () -> Unit, onMenu: () -> Unit) {
    AlertDialog(
        onDismissRequest = onResume,
        shape = RoundedCornerShape(20.dp),
        containerColor = SurfaceCream,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.pause_body),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            PrimaryButton(
                text = stringResource(R.string.resume),
                onClick = onResume,
                height = 52.dp,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                iconRes = R.drawable.icon_home,
                tintIcon = false,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

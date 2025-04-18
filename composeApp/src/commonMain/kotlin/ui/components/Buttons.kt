package ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@Composable
fun ButtonBottomNav(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    isActive: Boolean = false,
    onClick: () -> Unit,
) {
    var heightInPx by remember { mutableIntStateOf(0) }
    val interactionSource = remember { MutableInteractionSource() }
    val indication = ripple(
        bounded = true,
        color = Color.Gray,
        radius = with(LocalDensity.current) { (heightInPx / 2.3F).toDp() })

    Box(
        modifier = modifier
            .fillMaxHeight()
            .aspectRatio(1F),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .padding(bottom = 6.dp)
                .onGloballyPositioned { coordinates ->
                    heightInPx = coordinates.size.height
                }
                .clickable(
                    onClick = onClick,
                    interactionSource = interactionSource,
                    indication = indication
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                modifier = Modifier.fillMaxSize().scale(.5F),
                imageVector = icon,
                contentDescription = null,
                colorFilter = if (isActive) {
                    ColorFilter.tint(MaterialTheme.colorScheme.primary)
                } else null
            )
        }
    }
}
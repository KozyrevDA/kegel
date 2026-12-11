package ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.continue_str
import org.jetbrains.compose.resources.stringResource
import ui.theme.BrightBlue
import ui.theme.DividerGray
import ui.theme.ScarletRed
import utils.extensions.tdp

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
                } else if (ui.theme.storeStyle) ColorFilter.tint(ui.theme.Mist) else null
            )
        }
    }
}

@Composable
fun WhiteBlueButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    textSize: TextUnit = 26.tdp,
    modifier: Modifier = Modifier.size(350.dp, 65.dp),
) {
    val shape = RoundedCornerShape(19.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val backgroundColor = when {
        isPressed || isSelected -> BrightBlue
        ui.theme.storeStyle -> ui.theme.Graphite
        else -> MaterialTheme.colorScheme.background
    }
    val contentColor = if (isPressed || isSelected) Color.White else ui.theme.Ink

    Button(
        modifier = if (ui.theme.storeStyle) modifier else modifier.shadow(elevation = 8.dp, shape = shape),
        shape = shape,
        border = BorderStroke(1.dp, if (ui.theme.storeStyle && (isSelected || isPressed)) ui.theme.Coral else DividerGray),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        interactionSource = interactionSource,
        onClick = onClick
    ) {
        Text(
            text = text,
            fontSize = textSize,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ContinueButton(
    text: String = stringResource(Res.string.continue_str),
    isActive: Boolean = true,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier.size(320.dp, 55.dp),
) {
    val shape = RoundedCornerShape(50)

    Button(
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = ScarletRed,
            contentColor = Color.White,
        ),
        enabled = isActive,
        shape = shape,
        onClick = onClick
    ) {
        Text(
            text = text,
            fontSize = 20.tdp,
            fontWeight = FontWeight.Medium
        )
    }
}

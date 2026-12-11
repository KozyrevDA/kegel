package ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkColorScheme = darkColorScheme(
    primary = Coral, onPrimary = Night,
    secondary = Color(0xFF842923), onSecondary = White,
    tertiary = Coral, background = Night, onBackground = White,
    surface = Graphite, onSurface = White, onSurfaceVariant = Mist,
    surfaceVariant = Graphite, outline = Color(0xFF575C68),
    outlineVariant = DividerGray
)

val LightColorScheme = lightColorScheme(
    primary = DeepPurple,
    secondary = NeonGreen,
    tertiary = MangoOrange,
    background = White,
    onBackground = DarkGray
)

@Composable
fun KegelTheme(
    //darkTheme: Boolean = isSystemInDarkTheme(),
    darkTheme: Boolean = storeStyle,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (darkTheme) {
        true -> DarkColorScheme
        false -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
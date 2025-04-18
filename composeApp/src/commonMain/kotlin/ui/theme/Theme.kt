package ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkColorScheme = darkColorScheme(
    primary = DeepPurple,
    secondary = NeonGreen,
    tertiary = MangoOrange,
    background = Color.DarkGray,
    onBackground = Color.White
)

val LightColorScheme = lightColorScheme(
    primary = DeepPurple,
    secondary = NeonGreen,
    tertiary = MangoOrange,
    background = Color.White,
    onBackground = DarkGray
)

@Composable
fun KegelTheme(
    //darkTheme: Boolean = isSystemInDarkTheme(),
    darkTheme: Boolean = false,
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
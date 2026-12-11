package ui.theme

import Platform
import getPlatform
import androidx.compose.ui.graphics.Color

internal val storeStyle = getPlatform().name == Platform.Name.ANDROID
internal val Night = Color(0xFF0D0E11)
internal val Graphite = Color(0xFF22252D)
internal val Ember = Color(0xFFDA3028)
internal val Coral = Color(0xFFFF7569)
internal val Mist = Color(0xFFBFC3CD)
internal val Ink = if (storeStyle) Color.White else Color.Black

val White = Color(0xFFFFFFFF)
val LightGrayBackground = if (storeStyle) Graphite else Color(0xFFE0E0E0)
val SoftLavender = if (storeStyle) Coral else Color(0xFF9B7FFF)
val DeepPurple = if (storeStyle) Ember else Color(0xFF542AE7)
val MediumLavender = if (storeStyle) Coral else Color(0xFF825FFE)
val DarkGray = if (storeStyle) Mist else Color(0xFF555555)
val NeonGreen = if (storeStyle) Color(0xFF29795E) else Color(0xFF00CB25)
val MediumGray = if (storeStyle) Mist else Color(0xFFB1B1B1)
val SoftCream = if (storeStyle) Graphite else Color(0xFFFFF6E0)
val LightPeriwinkle = if (storeStyle) Graphite else Color(0xFFEFF0FF)
val PaleBlue = if (storeStyle) Graphite else Color(0xFFCFE6FF)
val SoftPeach = if (storeStyle) Graphite else Color(0xFFFEF5E4)
val MangoOrange = if (storeStyle) Coral else Color(0xFFF79712)
val DividerGray = if (storeStyle) Color(0xFF393D47) else Color(0xFFDFDFDF)
val EmeraldGreen = Color(0xFF008F1A)
val PurpleAccent = if (storeStyle) Coral else Color(0xFF6106EE)
val DeepIndigo = if (storeStyle) Ember else Color(0xFF2B00FF)
val ScarletRed = if (storeStyle) Ember else Color(0xFFFF1100)
val CloudyLilac = if (storeStyle) Graphite else Color(0xFFE8EDFB)
val SnowGray = Color(0xFFF6F6F6)
val IndigoBlue = Color(0xFF1D4ED8)
val Charcoal = Color(0xFF404040)
val BrightBlue = if (storeStyle) Ember else Color(0xFF007BFF)

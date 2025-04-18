package ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import io.github.alexzhirkevich.compottie.LottieAnimation
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition

@Composable
fun Lottie(modifier: Modifier = Modifier, lottieFile: String, iterationCount: Int) {
    val composition by rememberLottieComposition(spec = LottieCompositionSpec.JsonString(lottieFile))

    LottieAnimation(
        modifier = modifier,
        composition = composition,
        iterations = iterationCount
    )
}
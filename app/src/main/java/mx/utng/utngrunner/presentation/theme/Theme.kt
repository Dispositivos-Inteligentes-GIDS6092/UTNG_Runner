package mx.utng.utngrunner.presentation.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = ColorScheme(
    primary = Color(0xFFF9A825),
    secondary = Color(0xFF1A237E),
    tertiary = Color(0xFFD32F2F),
    background = Color.Black,
    surfaceContainer = Color(0xFF212121),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun UTNGRunnerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}

package fr.vlegall.tbm.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = TbmBlue,
    onPrimary = Neutral99,
    primaryContainer = TbmBlueLight,
    onPrimaryContainer = TbmBlueDark,
    secondary = TbmGreen,
    onSecondary = Neutral99,
    secondaryContainer = TbmGreenLight,
    onSecondaryContainer = TbmGreenDark,
    background = Neutral99,
    onBackground = Neutral10,
    surface = Neutral99,
    onSurface = Neutral10,
    surfaceVariant = Neutral95,
    onSurfaceVariant = Neutral20,
    error = ErrorRed,
    onError = Neutral99
)

private val DarkColors = darkColorScheme(
    primary = TbmBlueLight,
    onPrimary = TbmBlueDark,
    primaryContainer = TbmBlueDark,
    onPrimaryContainer = TbmBlueLight,
    secondary = TbmGreenLight,
    onSecondary = TbmGreenDark,
    secondaryContainer = TbmGreenDark,
    onSecondaryContainer = TbmGreenLight,
    background = Neutral10,
    onBackground = Neutral90,
    surface = Neutral10,
    onSurface = Neutral90,
    surfaceVariant = Neutral20,
    onSurfaceVariant = Neutral90,
    error = ErrorRed,
    onError = Neutral99
)

private val TbmShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TBMTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = TbmShapes,
        content = content
    )
}

package hr.ferit.grillpizza.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GrillPizzaLightColorScheme = lightColorScheme(
    primary = PrimaryRed,
    onPrimary = WhiteSurface,
    primaryContainer = ErrorContainer,
    onPrimaryContainer = PrimaryRedDark,

    secondary = GoldenYellow,
    onSecondary = Charcoal,
    secondaryContainer = WarningContainer,
    onSecondaryContainer = Charcoal,

    tertiary = SuccessGreen,
    onTertiary = WhiteSurface,

    background = CreamBackground,
    onBackground = PrimaryText,

    surface = WhiteSurface,
    onSurface = PrimaryText,
    surfaceVariant = CreamBackground,
    onSurfaceVariant = SecondaryText,

    error = ErrorRed,
    onError = WhiteSurface,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorRed,

    outline = BorderColor,
    outlineVariant = BorderColor
)

@Composable
fun GrillPizzaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GrillPizzaLightColorScheme,
        typography = GrillPizzaTypography,
        shapes = GrillPizzaShapes,
        content = content
    )
}

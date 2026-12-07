package app.poledance.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import app.poledance.designsystem.resources.Res
import app.poledance.designsystem.resources.cormorant_garamond_medium
import app.poledance.designsystem.resources.cormorant_garamond_semibold
import app.poledance.designsystem.resources.cormorant_garamond_semibold_italic
import app.poledance.designsystem.resources.dm_sans_medium
import app.poledance.designsystem.resources.dm_sans_regular
import app.poledance.designsystem.resources.dm_sans_semibold
import org.jetbrains.compose.resources.Font

private val Ink = Color(0xFF2E1F23)
private val InkMuted = Color(0xFF6E5459)
private val Blush = Color(0xFFF6E7E9)
private val Night = Color(0xFF1F1719)

/** Kolory z makiet: różowe tło, „szklane” karty (półprzezroczysta biel), ciemne zaznaczenie. */
private val colors =
    lightColorScheme(
        primary = Color(0xFF9A4652),
        onPrimary = Color.White,
        background = Blush,
        onBackground = Ink,
        surface = Color(0x73FFFFFF),
        onSurface = Ink,
        onSurfaceVariant = InkMuted,
        outlineVariant = Color(0xBFFFFFFF),
        // Rozwijane menu (np. Poziom): jasny róż zamiast domyślnego fioletu Material.
        surfaceContainer = Color(0xFFFBF1F2),
        inverseSurface = Night,
        inverseOnSurface = Color.White,
    )

private val LocalDisplayFont = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

/** Czcionki z makiet: DM Sans dla tekstu, Cormorant Garamond dla nagłówków. */
object PoleDanceTheme {
    /** Cormorant Garamond (500, 600 i 600 kursywą) do nagłówków: tytuł ekranu, nazwa elementu, sekcje karty, nazwa aplikacji na ekranie Start. */
    val displayFont: FontFamily
        @Composable
        @ReadOnlyComposable
        get() = LocalDisplayFont.current
}

@Composable
fun PoleDanceTheme(content: @Composable () -> Unit) {
    val displayFont =
        FontFamily(
            Font(Res.font.cormorant_garamond_medium, FontWeight.Medium),
            Font(Res.font.cormorant_garamond_semibold, FontWeight.SemiBold),
            Font(Res.font.cormorant_garamond_semibold_italic, FontWeight.SemiBold, FontStyle.Italic),
        )
    val textFont =
        FontFamily(
            Font(Res.font.dm_sans_regular, FontWeight.Normal),
            Font(Res.font.dm_sans_medium, FontWeight.Medium),
            Font(Res.font.dm_sans_semibold, FontWeight.SemiBold),
        )
    CompositionLocalProvider(LocalDisplayFont provides displayFont) {
        MaterialTheme(colorScheme = colors, typography = typographyWith(textFont)) { Background(content) }
    }
}

/** Domyślna typografia Material z DM Sans w każdym stylu; rozmiary ustawiają ekrany. */
private fun typographyWith(font: FontFamily): Typography {
    fun TextStyle.withFont() = copy(fontFamily = font)
    return with(Typography()) {
        Typography(
            displayLarge = displayLarge.withFont(),
            displayMedium = displayMedium.withFont(),
            displaySmall = displaySmall.withFont(),
            headlineLarge = headlineLarge.withFont(),
            headlineMedium = headlineMedium.withFont(),
            headlineSmall = headlineSmall.withFont(),
            titleLarge = titleLarge.withFont(),
            titleMedium = titleMedium.withFont(),
            titleSmall = titleSmall.withFont(),
            bodyLarge = bodyLarge.withFont(),
            bodyMedium = bodyMedium.withFont(),
            bodySmall = bodySmall.withFont(),
            labelLarge = labelLarge.withFont(),
            labelMedium = labelMedium.withFont(),
            labelSmall = labelSmall.withFont(),
        )
    }
}

@Composable
private fun Background(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Blush)
            .drawBehind {
                // Dwie miękkie poświaty jak w makiecie: prawy górny i lewy dolny róg.
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0xFFE9B7C0), Color(0x00E9B7C0)),
                        center = Offset(size.width * 0.9f, 0f),
                        radius = size.width * 1.1f,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0xFFF1D2D7), Color(0x00F1D2D7)),
                        center = Offset(0f, size.height),
                        radius = size.width * 0.9f,
                    ),
                )
            },
    ) { content() }
}

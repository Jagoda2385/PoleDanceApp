package app.poledance.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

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

@Composable
fun PoleDanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors) {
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
}

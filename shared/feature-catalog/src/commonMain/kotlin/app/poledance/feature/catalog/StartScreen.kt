package app.poledance.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.designsystem.PoleDanceIcons
import app.poledance.designsystem.PoleDanceTheme
import app.poledance.feature.catalog.resources.Res
import app.poledance.feature.catalog.resources.app_name
import app.poledance.feature.catalog.resources.start_button
import app.poledance.feature.catalog.resources.start_footer
import app.poledance.feature.catalog.resources.start_tagline
import org.jetbrains.compose.resources.stringResource

/** Tag przycisku „Zaczynamy” dla testów UI (jego tekst zależy od języka). */
const val START_BUTTON_TAG = "start-button"

/** Położenie rury z makiety (x = 250 z 390) i górnej krawędzi nazwy (y = 486 z 844). */
private const val POLE_X = 0.64f
private const val TITLE_Y = 0.576f

/**
 * Ekran powitalny z makiety `Start`: świecąca rura na różowym gradiencie, nazwa aplikacji i
 * „Zaczynamy”. Pokazuje się tylko przy pierwszym uruchomieniu; o tym decyduje aplikacja.
 */
@Composable
fun StartScreen(onStart: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize().drawBehind { drawStartBackground() }) {
        Column(
            Modifier.padding(start = 28.dp).width(210.dp).offset(y = maxHeight * TITLE_Y),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(Res.string.app_name),
                fontFamily = PoleDanceTheme.displayFont,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                fontSize = 60.sp,
                lineHeight = 57.sp,
                letterSpacing = (-0.5).sp,
                color = colors.onBackground,
            )
            Text(
                stringResource(Res.string.start_tagline),
                fontFamily = PoleDanceTheme.displayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                color = colors.onBackground,
            )
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 22.dp, end = 22.dp, bottom = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            StartButton(onStart)
            Text(stringResource(Res.string.start_footer), fontSize = 13.sp, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun StartButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(30.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .shadow(14.dp, shape, ambientColor = colors.onBackground, spotColor = colors.onBackground)
                .testTag(START_BUTTON_TAG),
    ) {
        Row(
            Modifier.padding(start = 26.dp, end = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.start_button), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Box(
                Modifier.size(42.dp).background(colors.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    PoleDanceIcons.Transition,
                    contentDescription = null,
                    tint = colors.inverseSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Tło z makiety odtworzone gradientami (rozmycie `blur` działa na Androidzie dopiero od 12):
 * różowy gradient z jaśniejszą plamą, szeroka poświata wokół rury, rura z miękkim blaskiem.
 */
private fun DrawScope.drawStartBackground() {
    drawRect(
        Brush.verticalGradient(
            0f to Color(0xFFDFA3AF),
            0.45f to Color(0xFFEBC1C9),
            0.8f to Color(0xFFF4DDE1),
            1f to Color(0xFFF6E7E9),
        ),
    )
    drawRect(
        Brush.radialGradient(
            listOf(Color(0xFFF8E4E8), Color(0x00F8E4E8)),
            center = Offset(size.width * 0.7f, size.height * 0.3f),
            radius = size.width * 0.56f,
        ),
    )
    val poleX = size.width * POLE_X
    glowBand(poleX, halfWidth = 100.dp.toPx(), Color(0x66FFCEDA), Color(0xCCFFFFFF))
    glowBand(poleX, halfWidth = 60.dp.toPx(), Color(0x00FFBACB), Color(0x99FFBACB))
    glowBand(poleX, halfWidth = 12.dp.toPx(), Color(0x00FFFFFF), Color(0xE6FFFFFF))
    val lineWidth = 3.dp.toPx()
    drawRect(
        Brush.verticalGradient(
            0f to Color(0x59FFFFFF),
            0.18f to Color.White,
            0.82f to Color.White,
            1f to Color(0x59FFFFFF),
        ),
        topLeft = Offset(poleX - lineWidth / 2, 0f),
        size = Size(lineWidth, size.height),
    )
}

/** Pionowy pas światła wokół [centerX]: od przezroczystego na brzegach przez [middle] do [center]. */
private fun DrawScope.glowBand(
    centerX: Float,
    halfWidth: Float,
    middle: Color,
    center: Color,
) {
    drawRect(
        Brush.horizontalGradient(
            0f to Color.Transparent,
            0.25f to middle,
            0.5f to center,
            0.75f to middle,
            1f to Color.Transparent,
            startX = centerX - halfWidth,
            endX = centerX + halfWidth,
        ),
        topLeft = Offset(centerX - halfWidth, 0f),
        size = Size(halfWidth * 2, size.height),
    )
}

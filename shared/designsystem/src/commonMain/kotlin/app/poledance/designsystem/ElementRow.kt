package app.poledance.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.designsystem.resources.Res
import app.poledance.designsystem.resources.kind_combo
import app.poledance.designsystem.resources.kind_exercise
import app.poledance.designsystem.resources.kind_move
import app.poledance.designsystem.resources.kind_transition
import app.poledance.designsystem.resources.kind_trick
import app.poledance.designsystem.resources.level_of_six
import app.poledance.designsystem.resources.status_know
import app.poledance.designsystem.resources.status_learning
import app.poledance.designsystem.resources.status_want
import app.poledance.domain.Kind
import app.poledance.domain.LearningStatus
import app.poledance.domain.LocalizedText
import org.jetbrains.compose.resources.stringResource

/**
 * Wiersz elementu na liście (katalog, wyniki wyszukiwania, Moje, combo na karcie).
 * [highlight] to dodatkowa linijka w kolorze akcentu, np. „Inna nazwa: …” w wynikach wyszukiwania.
 */
@Composable
fun ElementRow(
    name: LocalizedText,
    kind: Kind,
    level: Int,
    onClick: () -> Unit,
    highlight: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            // Co najmniej 64 dp jak w makiecie; wiersz z dodatkową linijką ma trzy linijki i rośnie.
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Thumbnail(kind)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                name.inLanguage(LocalLocale.current.language),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (highlight != null) {
                Text(
                    highlight,
                    fontSize = 12.sp,
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(kindName(kind), fontSize = 12.sp, color = colors.onSurfaceVariant, maxLines = 1)
        }
        Text(levelText(level), fontSize = 12.sp, color = colors.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Icon(
            PoleDanceIcons.Chevron,
            contentDescription = null,
            tint = colors.onSurface,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Nazwa Rodzaju w liczbie pojedynczej („Figura”, „Trick”…). */
@Composable
fun kindName(kind: Kind): String =
    stringResource(
        when (kind) {
            Kind.MOVE -> Res.string.kind_move
            Kind.TRICK -> Res.string.kind_trick
            Kind.TRANSITION -> Res.string.kind_transition
            Kind.COMBO -> Res.string.kind_combo
            Kind.EXERCISE -> Res.string.kind_exercise
        },
    )

/** Nazwa Statusu nauki: „Chcę umieć”, „Uczę się”, „Umiem”. */
@Composable
fun learningStatusName(status: LearningStatus): String =
    stringResource(
        when (status) {
            LearningStatus.WANT -> Res.string.status_want
            LearningStatus.LEARNING -> Res.string.status_learning
            LearningStatus.KNOW -> Res.string.status_know
        },
    )

/** „Poziom 3/6”: liczba, bo słownik nie nazywa poziomów słowami. */
@Composable
fun levelText(level: Int): String = stringResource(Res.string.level_of_six, level)

/** Miejsce na zdjęcie figury i tricku; combo i przejście mają ikonę zamiast zdjęcia. */
@Composable
private fun Thumbnail(kind: Kind) {
    val icon: ImageVector? =
        when (kind) {
            Kind.COMBO -> PoleDanceIcons.Combo
            Kind.TRANSITION -> PoleDanceIcons.Transition
            else -> null
        }
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier
            .size(48.dp)
            .clip(shape)
            .background(
                if (icon == null) {
                    Brush.linearGradient(listOf(Color(0xFFE4AFB9), Color(0xFFF4DCE0)))
                } else {
                    Brush.linearGradient(listOf(Color(0xBFFFFFFF), Color(0xBFFFFFFF)))
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

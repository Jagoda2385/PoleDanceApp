package app.poledance.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.designsystem.learningStatusName
import app.poledance.domain.LearningStatus
import app.poledance.domain.NOTE_MAX_LENGTH
import app.poledance.feature.catalog.resources.Res
import app.poledance.feature.catalog.resources.note_counter
import app.poledance.feature.catalog.resources.note_placeholder
import app.poledance.feature.catalog.resources.your_note
import app.poledance.feature.catalog.resources.your_status
import org.jetbrains.compose.resources.stringResource

/** Licznik znaków notatki pojawia się dopiero blisko limitu. */
internal const val NOTE_COUNTER_FROM = 1800

internal fun statusTag(status: LearningStatus) = "status-${status.name}"

internal const val NOTE_FIELD_TAG = "note-field"

/** „Twój status” z makiety `Figura`: trzy przyciski w „szklanej” pigułce, wybrany ciemny. */
@Composable
internal fun StatusToggle(
    selected: LearningStatus?,
    onClick: (LearningStatus) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val title = stringResource(Res.string.your_status)
    val shape = RoundedCornerShape(27.dp)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(1.dp, colors.outlineVariant, shape)
                .padding(5.dp)
                .semantics { contentDescription = title }
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LearningStatus.entries.forEach { status ->
                val isSelected = status == selected
                Box(
                    Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.inverseSurface else Color.Transparent)
                        // Zaznaczony przycisk da się dotknąć ponownie: zdejmuje status.
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onClick(status) })
                        .testTag(statusTag(status)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        learningStatusName(status),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) colors.inverseOnSurface else colors.onSurface,
                    )
                }
            }
        }
    }
}

/** „Twoja notatka” z makiety: pole bez przycisku „Zapisz”, bo zapis jest automatyczny. */
@Composable
internal fun NoteField(
    text: String,
    onTextChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val title = stringResource(Res.string.your_note)
    val shape = RoundedCornerShape(20.dp)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            textStyle =
                MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(fontSize = 15.sp, lineHeight = 22.sp, color = colors.onSurface),
                ),
            cursorBrush = SolidColor(colors.primary),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = title }
                    .testTag(NOTE_FIELD_TAG),
            decorationBox = { field ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        // Trzy linijki tekstu (22 dp) plus odstępy, jak rows="3" w makiecie.
                        .heightIn(min = 94.dp)
                        .clip(shape)
                        .background(Color(0x99FFFFFF))
                        .border(1.dp, colors.outlineVariant, shape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    if (text.isEmpty()) {
                        Text(
                            stringResource(Res.string.note_placeholder),
                            fontSize = 15.sp,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    field()
                }
            },
        )
        if (text.length >= NOTE_COUNTER_FROM) {
            Text(
                stringResource(Res.string.note_counter, text.length, NOTE_MAX_LENGTH),
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

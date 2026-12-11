package app.poledance.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.poledance.data.catalog.ElementSummary
import app.poledance.designsystem.PoleDanceIcons
import app.poledance.designsystem.PoleDanceTheme
import app.poledance.designsystem.kindName
import app.poledance.designsystem.levelText
import app.poledance.domain.Combo
import app.poledance.domain.Element
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.LearningStatus
import app.poledance.domain.LocalizedText
import app.poledance.domain.Move
import app.poledance.domain.Pole
import app.poledance.domain.Transition
import app.poledance.domain.Trick
import app.poledance.feature.catalog.resources.Res
import app.poledance.feature.catalog.resources.appears_in_combos
import app.poledance.feature.catalog.resources.back
import app.poledance.feature.catalog.resources.card_meta
import app.poledance.feature.catalog.resources.cautions
import app.poledance.feature.catalog.resources.cautions_note
import app.poledance.feature.catalog.resources.combos_with_this_move
import app.poledance.feature.catalog.resources.combos_with_this_trick
import app.poledance.feature.catalog.resources.description_in_polish
import app.poledance.feature.catalog.resources.element_not_found
import app.poledance.feature.catalog.resources.from_element
import app.poledance.feature.catalog.resources.how_to_do_it
import app.poledance.feature.catalog.resources.how_to_get_in
import app.poledance.feature.catalog.resources.how_to_transition
import app.poledance.feature.catalog.resources.other_names
import app.poledance.feature.catalog.resources.pole_spin
import app.poledance.feature.catalog.resources.pole_static
import app.poledance.feature.catalog.resources.poles_both
import app.poledance.feature.catalog.resources.sequence
import app.poledance.feature.catalog.resources.spotting
import app.poledance.feature.catalog.resources.spotting_note
import app.poledance.feature.catalog.resources.tips
import app.poledance.feature.catalog.resources.to_element
import app.poledance.feature.catalog.resources.trick_entry
import app.poledance.feature.catalog.resources.trick_execution
import app.poledance.feature.catalog.resources.trick_landing
import app.poledance.feature.catalog.resources.watch_video
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Ekran podpięty do ViewModelu; wygląd jest w bezstanowym [ElementScreen]. */
@Composable
fun ElementRoute(
    viewModel: ElementViewModel,
    onBack: () -> Unit,
    onElementClick: (ElementId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    // Aplikacja w tle (albo karta zasłonięta): notatka zapisuje się od razu, bez czekania na przerwę w pisaniu.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.saveNoteNow() }
    ElementScreen(
        state = state,
        note = viewModel.note,
        onBack = onBack,
        onElementClick = onElementClick,
        onStatusClick = viewModel::onStatusClick,
        onNoteChange = viewModel::onNoteChange,
        modifier = modifier,
    )
}

@Composable
fun ElementScreen(
    state: ElementUiState,
    note: String,
    onBack: () -> Unit,
    onElementClick: (ElementId) -> Unit,
    onStatusClick: (LearningStatus) -> Unit,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val language = LocalLocale.current.language
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = insets.calculateTopPadding() + 8.dp,
                bottom = insets.calculateBottomPadding() + 22.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            IconButton(onClick = onBack) {
                Icon(
                    CatalogIcons.Back,
                    contentDescription = stringResource(Res.string.back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        when (state) {
            ElementUiState.Loading -> {
                Unit
            }

            ElementUiState.NotFound -> {
                item { Muted(stringResource(Res.string.element_not_found)) }
            }

            is ElementUiState.Loaded -> {
                card(state, language, onElementClick, onStatusClick)
                // Na końcu każdej karty, jak w makiecie Figura.
                item(key = "note") { NoteField(note, onNoteChange) }
            }
        }
    }
}

private fun LazyListScope.card(
    state: ElementUiState.Loaded,
    language: String,
    onElementClick: (ElementId) -> Unit,
    onStatusClick: (LearningStatus) -> Unit,
) {
    val element = state.element
    if (element !is Combo) item { PhotoPlaceholder() }
    item { Header(element, language) }
    // Pod „Zobacz film”, jak w makiecie Figura.
    item(key = "status") { StatusToggle(state.status, onStatusClick) }
    // Kryterium 18: tekst bez tłumaczenia jest po polsku, z informacją o tym.
    if (element.cardTexts().any { it.en == null } && language != "pl") {
        item { Muted(stringResource(Res.string.description_in_polish)) }
    }
    when (element) {
        is Move -> {
            item { Steps(stringResource(Res.string.how_to_get_in), element.instructions, language) }
            element.cautions?.let {
                item {
                    Note(
                        stringResource(Res.string.cautions),
                        it,
                        stringResource(Res.string.cautions_note),
                        language,
                    )
                }
            }
            combos(Res.string.combos_with_this_move, state.combos, onElementClick)
        }

        is Trick -> {
            item {
                Steps(
                    stringResource(
                        Res.string.how_to_do_it,
                    ),
                    element.instructions,
                    language,
                    labels =
                        trickStepLabels.map {
                            stringResource(it)
                        },
                )
            }
            element.spotting?.let {
                item {
                    Note(
                        stringResource(Res.string.spotting),
                        it,
                        stringResource(Res.string.spotting_note),
                        language,
                    )
                }
            }
            combos(Res.string.combos_with_this_trick, state.combos, onElementClick)
        }

        is Transition -> {
            item { Ends(element, state.related, language, onElementClick) }
            item { Steps(stringResource(Res.string.how_to_transition), element.instructions, language) }
            element.cautions?.let { item { Note(stringResource(Res.string.cautions), it, note = null, language) } }
            combos(Res.string.appears_in_combos, state.combos, onElementClick)
        }

        is Combo -> {
            item { Sequence(element, state.related, language, onElementClick) }
            element.tips?.let { item { Note(stringResource(Res.string.tips), it, note = null, language) } }
        }
    }
}

private val trickStepLabels = listOf(Res.string.trick_entry, Res.string.trick_execution, Res.string.trick_landing)

/** Teksty karty, które mogą nie mieć tłumaczenia (nazwa ma własną regułę). */
private fun Element.cardTexts(): List<LocalizedText> =
    when (this) {
        is Move -> instructions + listOfNotNull(cautions)
        is Trick -> instructions + listOfNotNull(spotting)
        is Transition -> instructions + listOfNotNull(cautions)
        is Combo -> listOfNotNull(tips)
    }

@Composable
private fun PhotoPlaceholder() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFE4AFB9), Color(0xFFF4DCE0)))),
    )
}

@Composable
private fun Header(
    element: Element,
    language: String,
) {
    val colors = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(
                Res.string.card_meta,
                kindName(element.kind),
                stringResource(poleLabel(element.poles)),
                levelText(element.level),
            ),
            fontSize = 13.sp,
            color = colors.onSurfaceVariant,
        )
        Text(
            element.name.inLanguage(language),
            fontFamily = PoleDanceTheme.displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            // Długie nazwy przejść zawijają się; bez tego linie serifa nachodzą na siebie.
            lineHeight = 34.sp,
            modifier = Modifier.semantics { heading() },
        )
        if (element.aliases.isNotEmpty()) {
            Text(
                stringResource(Res.string.other_names, element.aliases.joinToString { it.text }),
                fontSize = 14.sp,
                color = colors.onSurfaceVariant,
            )
        }
        element.videoUrl?.let { url ->
            Text(
                stringResource(Res.string.watch_video),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.inverseOnSurface,
                modifier =
                    Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(colors.inverseSurface)
                        .clickable(role = Role.Button) { uriHandler.openUri(url) }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}

private fun poleLabel(poles: Set<Pole>): StringResource =
    when {
        poles.size > 1 -> Res.string.poles_both
        Pole.SPIN in poles -> Res.string.pole_spin
        else -> Res.string.pole_static
    }

/** Szklana karta z tytułem sekcji, jak w makietach. */
@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            title,
            fontFamily = PoleDanceTheme.displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            modifier =
                Modifier
                    .semantics {
                        heading()
                    },
        )
        content()
    }
}

/** Ponumerowane punkty Instrukcji; trick ma do tego stałe podpisy punktów. */
@Composable
private fun Steps(
    title: String,
    steps: List<LocalizedText>,
    language: String,
    labels: List<String> = emptyList(),
) {
    if (steps.isEmpty()) return
    Section(title) {
        steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberDot((index + 1).toString())
                Column(Modifier.weight(1f)) {
                    labels.getOrNull(index)?.let { Text(it, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
                    Text(step.inLanguage(language), fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun NumberDot(text: String) {
    Box(
        Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.inverseSurface),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.inverseOnSurface,
        )
    }
}

@Composable
private fun Note(
    title: String,
    text: LocalizedText,
    note: String?,
    language: String,
) {
    Section(title) {
        Text(text.inLanguage(language), fontSize = 15.sp)
        note?.let { Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary) }
    }
}

private fun LazyListScope.combos(
    title: StringResource,
    combos: List<ElementSummary>,
    onElementClick: (ElementId) -> Unit,
) {
    if (combos.isEmpty()) return
    item { SectionTitle(stringResource(title)) }
    combos.forEach { combo ->
        item(key = "combo-${combo.id.value}") { ElementRow(combo, onClick = { onElementClick(combo.id) }) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        fontFamily = PoleDanceTheme.displayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        modifier = Modifier.padding(top = 6.dp).semantics { heading() },
    )
}

/** „Z elementu” i „Do elementu” Przejścia jako linki do kart. */
@Composable
private fun Ends(
    transition: Transition,
    related: Map<ElementId, Element>,
    language: String,
    onElementClick: (ElementId) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val ends = listOf(Res.string.from_element to transition.fromId, Res.string.to_element to transition.toId)
        ends.forEach { (label, id) ->
            related[id]?.let {
                LinkRow(
                    label = stringResource(label),
                    name = it.name.inLanguage(language),
                    onClick = { onElementClick(id) },
                )
            }
        }
    }
}

/** Kroki combo po kolei: Figury i Tricki numerowane, Przejścia ze strzałką, jak w makiecie. */
@Composable
private fun Sequence(
    combo: Combo,
    related: Map<ElementId, Element>,
    language: String,
    onElementClick: (ElementId) -> Unit,
) {
    Section(stringResource(Res.string.sequence)) {
        var number = 0
        combo.steps.forEach { id ->
            val step = related[id] ?: return@forEach
            val isTransition = step.kind == Kind.TRANSITION
            if (!isTransition) number++
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button) { onElementClick(id) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NumberDot(if (isTransition) "→" else number.toString())
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        kindName(step.kind),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(step.name.inLanguage(language), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Icon(PoleDanceIcons.Chevron, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LinkRow(
    label: String,
    name: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = colors.onSurfaceVariant)
            Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Icon(PoleDanceIcons.Chevron, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun Muted(text: String) {
    Text(text, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

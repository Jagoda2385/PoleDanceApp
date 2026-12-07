package app.poledance.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.feature.catalog.resources.Res
import app.poledance.feature.catalog.resources.back_to_catalog
import app.poledance.feature.catalog.resources.combos_with
import app.poledance.feature.catalog.resources.group_with_count
import app.poledance.feature.catalog.resources.kind_combos
import app.poledance.feature.catalog.resources.kind_exercise
import app.poledance.feature.catalog.resources.kind_moves
import app.poledance.feature.catalog.resources.kind_transitions
import app.poledance.feature.catalog.resources.kind_tricks
import app.poledance.feature.catalog.resources.no_results_in_tab
import app.poledance.feature.catalog.resources.not_found
import app.poledance.feature.catalog.resources.search_placeholder
import org.jetbrains.compose.resources.stringResource

/** Tag pola wyszukiwania dla testów UI. */
const val SEARCH_FIELD_TAG = "searchField"

/** Ekran podpięty do ViewModelu; wygląd jest w bezstanowym [SearchScreen]. */
@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onElementClick: (ElementId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    SearchScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onKindSelected = viewModel::selectKind,
        onBack = onBack,
        onElementClick = onElementClick,
        modifier = modifier,
    )
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onKindSelected: (Kind?) -> Unit,
    onBack: () -> Unit,
    onElementClick: (ElementId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val hasQuery = state.query.isNotBlank()
    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding(),
        contentPadding =
            PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = insets.calculateTopPadding() + 16.dp,
                bottom = insets.calculateBottomPadding() + 22.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SearchField(query = state.query, onQueryChange = onQueryChange, onBack = onBack) }
        if (hasQuery) {
            item { KindTabs(selected = state.kind, onSelected = onKindSelected) }
            state.visibleGroups.forEach { group ->
                item(key = group.heading.toString()) { GroupHeading(group) }
                items(group.hits, key = { "${group.heading}-${it.element.id.value}" }) { hit ->
                    ElementRow(
                        hit.element,
                        onClick = { onElementClick(hit.element.id) },
                        matchedAlias = hit.matchedAlias,
                    )
                }
            }
            if (!state.isLoading) {
                if (state.visibleGroups.isEmpty()) {
                    item { MutedText(stringResource(Res.string.no_results_in_tab)) }
                }
                // Kryterium 13: bez przycisku dodawania własnego elementu, który dojdzie w kawałku 3.
                item { NotFoundCard() }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(27.dp)
    val focus = remember { FocusRequester() }
    // Tekst pola żyje tu (TextFieldState); ViewModel dostaje każdą jego zmianę.
    val text = rememberTextFieldState(initialText = query)
    LaunchedEffect(text) { snapshotFlow { text.text.toString() }.collect(onQueryChange) }
    // Ekran otwiera się z klawiaturą, gotowy do pisania.
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onBack) {
            Icon(
                CatalogIcons.Back,
                contentDescription = stringResource(Res.string.back_to_catalog),
                tint = colors.onSurface,
            )
        }
        Box(
            Modifier
                .weight(1f)
                .height(54.dp)
                .clip(shape)
                .background(colors.surface)
                .border(1.dp, colors.outlineVariant, shape)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (text.text.isEmpty()) {
                Text(stringResource(Res.string.search_placeholder), fontSize = 15.sp, color = colors.onSurfaceVariant)
            }
            BasicTextField(
                state = text,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = TextStyle(fontSize = 15.sp, color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag(SEARCH_FIELD_TAG),
            )
        }
    }
}

@Composable
private fun GroupHeading(group: SearchGroup) {
    val title =
        when (val heading = group.heading) {
            is SearchGroupHeading.OfKind -> {
                stringResource(heading.kind.groupTitle())
            }

            is SearchGroupHeading.CombosWith -> {
                stringResource(Res.string.combos_with, heading.element.name.inLanguage(Locale.current.language))
            }
        }
    Text(
        stringResource(Res.string.group_with_count, title, group.hits.size),
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun NotFoundCard() {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(18.dp),
    ) {
        Text(stringResource(Res.string.not_found), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MutedText(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

private fun Kind.groupTitle() =
    when (this) {
        Kind.MOVE -> Res.string.kind_moves
        Kind.TRICK -> Res.string.kind_tricks
        Kind.TRANSITION -> Res.string.kind_transitions
        Kind.COMBO -> Res.string.kind_combos
        Kind.EXERCISE -> Res.string.kind_exercise
    }

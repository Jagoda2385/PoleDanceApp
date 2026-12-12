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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.data.catalog.CatalogFilter
import app.poledance.data.catalog.ElementSummary
import app.poledance.designsystem.PoleDanceTheme
import app.poledance.domain.ElementId
import app.poledance.domain.Kind
import app.poledance.domain.Pole
import app.poledance.feature.catalog.resources.Res
import app.poledance.feature.catalog.resources.catalog_title
import app.poledance.feature.catalog.resources.element_count
import app.poledance.feature.catalog.resources.empty_for_filters
import app.poledance.feature.catalog.resources.kind_all
import app.poledance.feature.catalog.resources.kind_combo
import app.poledance.feature.catalog.resources.kind_combos
import app.poledance.feature.catalog.resources.kind_exercise
import app.poledance.feature.catalog.resources.kind_filter_label
import app.poledance.feature.catalog.resources.kind_move
import app.poledance.feature.catalog.resources.kind_moves
import app.poledance.feature.catalog.resources.kind_transition
import app.poledance.feature.catalog.resources.kind_transitions
import app.poledance.feature.catalog.resources.kind_trick
import app.poledance.feature.catalog.resources.kind_tricks
import app.poledance.feature.catalog.resources.level_all
import app.poledance.feature.catalog.resources.level_filter
import app.poledance.feature.catalog.resources.level_filter_selected
import app.poledance.feature.catalog.resources.level_of_six
import app.poledance.feature.catalog.resources.other_name
import app.poledance.feature.catalog.resources.pole_spin
import app.poledance.feature.catalog.resources.pole_static
import app.poledance.feature.catalog.resources.search_hint
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Ekran podpięty do ViewModelu; wygląd jest w bezstanowym [CatalogScreen]. */
@Composable
fun CatalogRoute(
    viewModel: CatalogViewModel,
    onSearchClick: () -> Unit,
    onElementClick: (ElementId) -> Unit,
    modifier: Modifier = Modifier,
    bottomOverlay: Dp = 0.dp,
) {
    val state by viewModel.state.collectAsState()
    CatalogScreen(
        state = state,
        onKindSelected = viewModel::selectKind,
        onPoleToggled = viewModel::togglePole,
        onLevelSelected = viewModel::selectLevel,
        onSearchClick = onSearchClick,
        onElementClick = onElementClick,
        modifier = modifier,
        bottomOverlay = bottomOverlay,
    )
}

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    onKindSelected: (Kind?) -> Unit,
    onPoleToggled: (Pole) -> Unit,
    onLevelSelected: (Int?) -> Unit,
    onSearchClick: () -> Unit,
    onElementClick: (ElementId) -> Unit,
    modifier: Modifier = Modifier,
    bottomOverlay: Dp = 0.dp,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = insets.calculateTopPadding() + 16.dp,
                // bottomOverlay: miejsce na to, co leży nad listą u dołu (dolne menu), żeby nie zasłaniało ostatniego wiersza.
                bottom = insets.calculateBottomPadding() + 22.dp + bottomOverlay,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SearchEntry(onClick = onSearchClick) }
        item { Header(count = state.elements.size, showCount = !state.isLoading) }
        item { KindTabs(selected = state.filter.kind, onSelected = onKindSelected) }
        item { FilterChips(filter = state.filter, onPoleToggled = onPoleToggled, onLevelSelected = onLevelSelected) }
        items(state.elements, key = { it.id.value }) { ElementRow(it, onClick = { onElementClick(it.id) }) }
        if (!state.isLoading && state.elements.isEmpty()) {
            item { EmptyForFilters() }
        }
    }
}

/** Pole „Szukaj w katalogu” na górze katalogu; dotknięcie otwiera ekran Szukaj. */
@Composable
private fun SearchEntry(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(27.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            CatalogIcons.Search,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Text(stringResource(Res.string.search_hint), fontSize = 15.sp, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun Header(
    count: Int,
    showCount: Boolean,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            stringResource(Res.string.catalog_title),
            fontFamily = PoleDanceTheme.displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
        )
        if (showCount) {
            Text(
                pluralStringResource(Res.plurals.element_count, count, count),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val kindTabs: List<Pair<Kind?, StringResource>> =
    listOf(
        null to Res.string.kind_all,
        Kind.MOVE to Res.string.kind_moves,
        Kind.TRICK to Res.string.kind_tricks,
        Kind.COMBO to Res.string.kind_combos,
        Kind.TRANSITION to Res.string.kind_transitions,
    )

@Composable
internal fun KindTabs(
    selected: Kind?,
    onSelected: (Kind?) -> Unit,
) {
    val label = stringResource(Res.string.kind_filter_label)
    val lineColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
    Row(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label }
            .selectableGroup()
            .drawBehind { drawLine(lineColor, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx()) },
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        kindTabs.forEach { (kind, text) ->
            val isSelected = kind == selected
            val accent = MaterialTheme.colorScheme.primary
            Box(
                Modifier
                    .height(44.dp)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelected(kind) })
                    .drawBehind {
                        if (isSelected) {
                            drawLine(
                                accent,
                                Offset(0f, size.height - 1.dp.toPx()),
                                Offset(
                                    size.width,
                                    size.height - 1.dp.toPx(),
                                ),
                                2.dp.toPx(),
                            )
                        }
                    }.padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(text),
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = with(MaterialTheme.colorScheme) { if (isSelected) onBackground else onSurfaceVariant },
                )
            }
        }
    }
}

@Composable
private fun FilterChips(
    filter: CatalogFilter,
    onPoleToggled: (Pole) -> Unit,
    onLevelSelected: (Int?) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(Pole.STATIC to Res.string.pole_static, Pole.SPIN to Res.string.pole_spin).forEach { (pole, text) ->
            val on = filter.pole == pole
            Pill(
                selected = on,
                modifier = Modifier.toggleable(value = on, role = Role.Switch, onValueChange = { onPoleToggled(pole) }),
            ) { Text(stringResource(text), fontSize = 14.sp, color = it) }
        }
        LevelPicker(level = filter.level, onLevelSelected = onLevelSelected)
    }
}

@Composable
private fun LevelPicker(
    level: Int?,
    onLevelSelected: (Int?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Pill(
            selected = level != null,
            modifier = Modifier.clickable(role = Role.DropdownList) { expanded = true },
        ) { color ->
            Text(
                if (level ==
                    null
                ) {
                    stringResource(Res.string.level_filter)
                } else {
                    stringResource(Res.string.level_filter_selected, level)
                },
                fontSize = 14.sp,
                color = color,
            )
            Icon(CatalogIcons.DropDown, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(stringResource(Res.string.level_all)) }, onClick = {
                onLevelSelected(null)
                expanded = false
            })
            (1..6).forEach { value ->
                DropdownMenuItem(text = { Text(stringResource(Res.string.level_filter_selected, value)) }, onClick = {
                    onLevelSelected(value)
                    expanded = false
                })
            }
        }
    }
}

/** Zaokrąglony przycisk filtra: zaznaczony jest ciemny, niezaznaczony „szklany” jak w makiecie. */
@Composable
private fun Pill(
    selected: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (Color) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(19.dp)
    Row(
        Modifier
            .height(38.dp)
            .clip(shape)
            .background(if (selected) colors.inverseSurface else colors.surface)
            .border(1.dp, if (selected) colors.inverseSurface else colors.outlineVariant, shape)
            .then(modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) { content(if (selected) colors.inverseOnSurface else colors.onSurface) }
}

/** Wiersz elementu na liście; [matchedAlias] pokazuje „Inna nazwa: …” w wynikach wyszukiwania. */
@Composable
internal fun ElementRow(
    element: ElementSummary,
    onClick: () -> Unit,
    matchedAlias: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            // Co najmniej 64 dp jak w makiecie; wiersz z „Inna nazwa” ma trzy linijki i rośnie.
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Thumbnail(element.kind)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                element.name.inLanguage(LocalLocale.current.language),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (matchedAlias != null) {
                Text(
                    stringResource(Res.string.other_name, matchedAlias),
                    fontSize = 12.sp,
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(stringResource(element.kind.label()), fontSize = 12.sp, color = colors.onSurfaceVariant, maxLines = 1)
        }
        Text(stringResource(Res.string.level_of_six, element.level), fontSize = 12.sp, color = colors.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Icon(CatalogIcons.Chevron, contentDescription = null, tint = colors.onSurface, modifier = Modifier.size(18.dp))
    }
}

/** Miejsce na zdjęcie figury i tricku; combo i przejście mają ikonę zamiast zdjęcia. */
@Composable
private fun Thumbnail(kind: Kind) {
    val icon: ImageVector? =
        when (kind) {
            Kind.COMBO -> CatalogIcons.Combo
            Kind.TRANSITION -> CatalogIcons.Transition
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

@Composable
private fun EmptyForFilters() {
    val dashColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
    Box(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(22.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
                )
            }.padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(Res.string.empty_for_filters),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun Kind.label(): StringResource =
    when (this) {
        Kind.MOVE -> Res.string.kind_move
        Kind.TRICK -> Res.string.kind_trick
        Kind.TRANSITION -> Res.string.kind_transition
        Kind.COMBO -> Res.string.kind_combo
        Kind.EXERCISE -> Res.string.kind_exercise
    }

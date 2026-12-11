package app.poledance.feature.mine

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.designsystem.ElementRow
import app.poledance.designsystem.PoleDanceTheme
import app.poledance.designsystem.learningStatusName
import app.poledance.domain.ElementId
import app.poledance.domain.LearningStatus
import app.poledance.feature.mine.resources.Res
import app.poledance.feature.mine.resources.empty_status
import app.poledance.feature.mine.resources.go_to_catalog
import app.poledance.feature.mine.resources.mine_title
import app.poledance.feature.mine.resources.status_tiles
import app.poledance.feature.mine.resources.tile_description
import org.jetbrains.compose.resources.stringResource

fun tileTag(status: LearningStatus) = "mine-tile-${status.name}"

const val GO_TO_CATALOG_TAG = "mine-go-to-catalog"

/** Ekran podpięty do ViewModelu; wygląd jest w bezstanowym [MineScreen]. */
@Composable
fun MineRoute(
    viewModel: MineViewModel,
    onElementClick: (ElementId) -> Unit,
    onGoToCatalog: () -> Unit,
    modifier: Modifier = Modifier,
    bottomOverlay: Dp = 0.dp,
) {
    val state by viewModel.state.collectAsState()
    MineScreen(state, viewModel::selectTile, onElementClick, onGoToCatalog, modifier, bottomOverlay)
}

/** Zakładka Moje z makiety `Listy`: kafelki statusów i elementy wybranego. Listy i własne elementy dojdą później. */
@Composable
fun MineScreen(
    state: MineUiState,
    onTileSelected: (LearningStatus) -> Unit,
    onElementClick: (ElementId) -> Unit,
    onGoToCatalog: () -> Unit,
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
                // bottomOverlay: miejsce na dolne menu, żeby nie zasłaniało ostatniego wiersza.
                bottom = insets.calculateBottomPadding() + 22.dp + bottomOverlay,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                stringResource(Res.string.mine_title),
                fontFamily = PoleDanceTheme.displayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
            )
        }
        item { Tiles(state, onTileSelected) }
        items(state.elements, key = { it.id.value }) { element ->
            ElementRow(element.name, element.kind, element.level, onClick = { onElementClick(element.id) })
        }
        if (!state.isLoading && state.elements.isEmpty()) {
            item { Empty(onGoToCatalog) }
        }
    }
}

@Composable
private fun Tiles(
    state: MineUiState,
    onTileSelected: (LearningStatus) -> Unit,
) {
    val label = stringResource(Res.string.status_tiles)
    Row(
        Modifier.fillMaxWidth().semantics { contentDescription = label }.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        mineTiles.forEach { status ->
            Tile(
                status = status,
                count = state.counts[status] ?: 0,
                isSelected = status == state.selected,
                onClick = { onTileSelected(status) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Kafelek jak w makiecie: wybrany ciemny, pozostałe „szklane”; liczba duża, nazwa statusu pod nią. */
@Composable
private fun Tile(
    status: LearningStatus,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    val name = learningStatusName(status)
    val description = stringResource(Res.string.tile_description, name, count)
    val content = if (isSelected) colors.inverseOnSurface else colors.onSurface
    Column(
        modifier
            .clip(shape)
            .background(if (isSelected) colors.inverseSurface else colors.surface)
            .border(1.dp, if (isSelected) colors.inverseSurface else colors.outlineVariant, shape)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .testTag(tileTag(status))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            count.toString(),
            fontFamily = PoleDanceTheme.displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            color = content,
        )
        Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = content, maxLines = 1)
    }
}

/** Pusty kafelek prowadzi dalej: to pierwsze, co zobaczy każda nowa użytkowniczka. */
@Composable
private fun Empty(onGoToCatalog: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(stringResource(Res.string.empty_status), fontSize = 14.sp, color = colors.onSurfaceVariant)
        Text(
            stringResource(Res.string.go_to_catalog),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.inverseOnSurface,
            modifier =
                Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(colors.inverseSurface)
                    .clickable(role = Role.Button, onClick = onGoToCatalog)
                    .testTag(GO_TO_CATALOG_TAG)
                    .padding(horizontal = 22.dp, vertical = 14.dp),
        )
    }
}

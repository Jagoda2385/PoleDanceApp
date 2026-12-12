package app.poledance.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.app.resources.Res
import app.poledance.app.resources.main_menu
import app.poledance.app.resources.tab_catalog
import app.poledance.app.resources.tab_lesson_plans
import app.poledance.app.resources.tab_mine
import app.poledance.designsystem.strokeIcon
import org.jetbrains.compose.resources.stringResource

/** Wysokość menu i jego odstęp od dołu: tyle miejsca listy pod menu zostawiają na końcu. */
internal val MainMenuSpace = 64.dp + 22.dp

internal fun tabTag(tab: Tab) = "main-menu-${tab.name}"

/** Ciemna „pigułka” z makiety: wybrana zakładka z ikoną i nazwą na jasnym tle, pozostałe tylko ikoną. */
@Composable
internal fun MainMenu(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val menuDescription = stringResource(Res.string.main_menu)
    Row(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(14.dp, CircleShape)
            .clip(CircleShape)
            .background(colors.inverseSurface)
            .padding(8.dp)
            .semantics { contentDescription = menuDescription }
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.entries.forEach { tab -> MenuItem(tab, isSelected = tab == selected, onClick = { onSelect(tab) }) }
    }
}

@Composable
private fun MenuItem(
    tab: Tab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(tab.label)
    val content = if (isSelected) colors.onBackground else colors.background
    Row(
        Modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(if (isSelected) colors.background else Color.Transparent)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label }
            .testTag(tabTag(tab))
            .padding(horizontal = if (isSelected) 18.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            tab.icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(if (isSelected) 20.dp else 22.dp),
        )
        // Nazwa tylko przy wybranej zakładce, jak w makiecie; pozostałe opisuje contentDescription.
        if (isSelected) Text(label, color = content, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

private val Tab.label
    get() =
        when (this) {
            Tab.Catalog -> Res.string.tab_catalog
            Tab.LessonPlans -> Res.string.tab_lesson_plans
            Tab.Mine -> Res.string.tab_mine
        }

/** Ikony z makiety (siatka 24×24). */
private val Tab.icon
    get() =
        when (this) {
            Tab.Catalog -> CatalogIcon
            Tab.LessonPlans -> LessonPlansIcon
            Tab.Mine -> MineIcon
        }

private val CatalogIcon =
    strokeIcon(
        "Catalog",
        "M6 4h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z" +
            "M15 4h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-3a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z" +
            "M6 13h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2z" +
            "M15 13h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-3a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2z",
    )
private val LessonPlansIcon =
    strokeIcon(
        "LessonPlans",
        "M8 4h8a3 3 0 0 1 3 3v11a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V7a3 3 0 0 1 3-3zM9 3v3h6V3M9 11h6M9 15h4",
    )
private val MineIcon = strokeIcon("Mine", "M7 4h10a1 1 0 0 1 1 1v15l-6-4-6 4V5a1 1 0 0 1 1-1z")

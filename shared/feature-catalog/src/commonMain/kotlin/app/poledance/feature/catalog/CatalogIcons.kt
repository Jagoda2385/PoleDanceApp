package app.poledance.feature.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ikony z makiety: ścieżki SVG w siatce 24×24, rysowane kreską (kolor nadaje Icon przez tint). */
internal object CatalogIcons {
    val Combo =
        strokeIcon(
            "Combo",
            "M8.5 19a2.5 2.5 0 1 1-5 0 2.5 2.5 0 1 1 5 0M20.5 5a2.5 2.5 0 1 1-5 0 2.5 2.5 0 1 1 5 0M8.5 19H17a3.5 3.5 0 0 0 0-7H7a3.5 3.5 0 0 1 0-7h8.5",
        )
    val Transition = strokeIcon("Transition", "M5 12h14M13 6l6 6-6 6")
    val Chevron = strokeIcon("Chevron", "M9 6l6 6-6 6")
    val DropDown = strokeIcon("DropDown", "M7 10l5 5 5-5")
    val Back = strokeIcon("Back", "M15 6l-6 6 6 6")
    val Search = strokeIcon("Search", "M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14zM20 20l-4-4")

    private fun strokeIcon(
        name: String,
        pathData: String,
    ) = ImageVector
        .Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(pathData),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
}

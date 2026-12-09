package app.poledance.feature.catalog

import androidx.compose.runtime.Composable
import app.poledance.data.catalog.ElementSummary
import app.poledance.feature.catalog.resources.Res
import app.poledance.feature.catalog.resources.other_name
import org.jetbrains.compose.resources.stringResource
import app.poledance.designsystem.ElementRow as DesignElementRow

/** Wiersz elementu z katalogu; [matchedAlias] pokazuje „Inna nazwa: …” w wynikach wyszukiwania. */
@Composable
internal fun ElementRow(
    element: ElementSummary,
    onClick: () -> Unit,
    matchedAlias: String? = null,
) = DesignElementRow(
    name = element.name,
    kind = element.kind,
    level = element.level,
    onClick = onClick,
    highlight = matchedAlias?.let { stringResource(Res.string.other_name, it) },
)

package app.poledance.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.poledance.app.resources.Res
import app.poledance.app.resources.coming_soon
import app.poledance.designsystem.PoleDanceTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Zakładka, której jeszcze nie ma (Konspekty, Moje): nazwa i zapowiedź, do czasu jej kawałka. */
@Composable
internal fun ComingSoonScreen(
    title: StringResource,
    description: StringResource,
    modifier: Modifier = Modifier,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Column(
        modifier
            .fillMaxSize()
            .padding(start = 22.dp, end = 22.dp, top = insets.calculateTopPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(title),
            fontFamily = PoleDanceTheme.displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
        )
        Text(
            stringResource(Res.string.coming_soon),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(stringResource(description), fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

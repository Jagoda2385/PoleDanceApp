package app.poledance.designsystem

import app.poledance.designsystem.resources.Res
import app.poledance.designsystem.resources.cormorant_garamond_medium
import app.poledance.designsystem.resources.cormorant_garamond_semibold
import app.poledance.designsystem.resources.cormorant_garamond_semibold_italic
import app.poledance.designsystem.resources.dm_sans_medium
import app.poledance.designsystem.resources.dm_sans_regular
import app.poledance.designsystem.resources.dm_sans_semibold
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getFontResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import kotlin.test.Test
import kotlin.test.assertContentEquals

class ThemeFontsTest {
    @OptIn(ExperimentalResourceApi::class)
    @Test
    fun everyThemeFontIsPackagedAsTrueType() =
        runTest {
            val fonts =
                listOf(
                    Res.font.cormorant_garamond_medium,
                    Res.font.cormorant_garamond_semibold,
                    Res.font.cormorant_garamond_semibold_italic,
                    Res.font.dm_sans_regular,
                    Res.font.dm_sans_medium,
                    Res.font.dm_sans_semibold,
                )
            for (font in fonts) {
                val bytes = getFontResourceBytes(getSystemResourceEnvironment(), font)
                // Every TrueType file starts with the version tag 0x00010000.
                assertContentEquals(byteArrayOf(0, 1, 0, 0), bytes.copyOfRange(0, 4), "$font")
            }
        }
}

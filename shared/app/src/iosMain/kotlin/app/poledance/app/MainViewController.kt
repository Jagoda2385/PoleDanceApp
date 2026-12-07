package app.poledance.app

import androidx.compose.ui.window.ComposeUIViewController
import app.poledance.data.catalog.createCatalogRepository
import app.poledance.feature.catalog.SETTINGS_FILE_NAME
import app.poledance.feature.catalog.createCatalogFilterStore
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

/** Wywoływane raz przy starcie aplikacji iOS (ContentView), więc zależności powstają raz na proces. */
@Suppress("ktlint:standard:function-naming", "FunctionName")
fun MainViewController(): UIViewController {
    val catalogRepository = createCatalogRepository()
    val catalogFilterStore = createCatalogFilterStore(applicationSupportPath(SETTINGS_FILE_NAME))
    return ComposeUIViewController { App(catalogRepository, catalogFilterStore) }
}

/** Plik w Application Support: dane aplikacji, niewidoczne w aplikacji Pliki. */
@OptIn(ExperimentalForeignApi::class) // wywołanie API Foundation z parametrem NSError
private fun applicationSupportPath(fileName: String): String {
    val directory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    return requireNotNull(directory?.path) { "Brak katalogu Application Support" } + "/" + fileName
}

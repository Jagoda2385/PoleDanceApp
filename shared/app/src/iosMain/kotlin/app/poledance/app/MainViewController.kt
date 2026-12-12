package app.poledance.app

import androidx.compose.ui.window.ComposeUIViewController
import app.poledance.data.catalog.createCatalogRepository
import app.poledance.data.user.createLearningRepository
import app.poledance.feature.catalog.SETTINGS_FILE_NAME
import app.poledance.feature.catalog.createCatalogFilterStore
import app.poledance.feature.catalog.createSettings
import app.poledance.feature.catalog.createStartStore
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

/** Wywoływane raz przy starcie aplikacji iOS (ContentView), więc zależności powstają raz na proces. */
@Suppress("ktlint:standard:function-naming", "FunctionName")
fun MainViewController(): UIViewController {
    val catalogRepository = createCatalogRepository()
    val learningRepository = createLearningRepository()
    // Zakres na cały proces: zapis notatki dokańcza się w nim, nawet gdy karta już się zamknęła.
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settings = createSettings(applicationSupportPath(SETTINGS_FILE_NAME))
    val catalogFilterStore = createCatalogFilterStore(settings)
    val startStore = createStartStore(settings)
    return ComposeUIViewController {
        App(catalogRepository, learningRepository, catalogFilterStore, startStore, appScope)
    }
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

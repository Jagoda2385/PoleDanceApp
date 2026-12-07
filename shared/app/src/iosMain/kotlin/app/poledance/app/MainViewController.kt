package app.poledance.app

import androidx.compose.ui.window.ComposeUIViewController
import app.poledance.data.catalog.createCatalogRepository
import platform.UIKit.UIViewController

@Suppress("ktlint:standard:function-naming", "FunctionName")
fun MainViewController(): UIViewController {
    val catalogRepository = createCatalogRepository()
    return ComposeUIViewController { App(catalogRepository) }
}

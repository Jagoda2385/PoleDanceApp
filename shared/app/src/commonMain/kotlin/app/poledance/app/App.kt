package app.poledance.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import app.poledance.feature.catalog.CatalogScreen

@Composable
fun App() {
    MaterialTheme {
        CatalogScreen()
    }
}

package app.poledance.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.poledance.app.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as PoleDanceApplication
        setContent {
            App(app.catalogRepository, app.learningRepository, app.catalogFilterStore, app.startStore, app.appScope)
        }
    }
}

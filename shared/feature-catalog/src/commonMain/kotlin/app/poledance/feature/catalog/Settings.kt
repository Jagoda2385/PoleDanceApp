package app.poledance.feature.catalog

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath

/** Plik ustawień aplikacji (DataStore wymaga rozszerzenia .preferences_pb). */
const val SETTINGS_FILE_NAME = "settings.preferences_pb"

/**
 * Plik ustawień, wspólny dla wszystkich magazynów (filtry katalogu, ekran Start). Na jeden plik może
 * przypadać tylko jeden DataStore w procesie, więc aplikacja tworzy [Settings] raz i przekazuje dalej.
 */
class Settings internal constructor(
    internal val dataStore: DataStore<Preferences>,
)

/** Ustawienia w pliku [path]; [scope] pozwala testom zamknąć plik i otworzyć go od nowa. */
fun createSettings(
    path: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): Settings = Settings(PreferenceDataStoreFactory.createWithPath(scope = scope) { path.toPath() })

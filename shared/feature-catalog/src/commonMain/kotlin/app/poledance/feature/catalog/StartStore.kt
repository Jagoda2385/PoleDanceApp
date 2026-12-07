package app.poledance.feature.catalog

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

/** Czy ekran Start został już zamknięty przyciskiem „Zaczynamy”; potem aplikacja otwiera się na katalogu. */
interface StartStore {
    suspend fun wasSeen(): Boolean

    suspend fun markSeen()
}

fun createStartStore(settings: Settings): StartStore = DataStoreStartStore(settings)

private class DataStoreStartStore(
    private val settings: Settings,
) : StartStore {
    override suspend fun wasSeen(): Boolean = settings.dataStore.data.first()[seenKey] ?: false

    override suspend fun markSeen() {
        settings.dataStore.edit { it[seenKey] = true }
    }

    private companion object {
        val seenKey = booleanPreferencesKey("start_seen")
    }
}

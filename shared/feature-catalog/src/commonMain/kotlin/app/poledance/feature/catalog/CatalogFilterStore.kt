package app.poledance.feature.catalog

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.poledance.data.catalog.CatalogFilter
import app.poledance.domain.Kind
import app.poledance.domain.Pole
import kotlinx.coroutines.flow.first

/** Ostatnie filtry katalogu, żeby po ponownym otwarciu aplikacji były takie jak wcześniej (kryterium 6). */
interface CatalogFilterStore {
    suspend fun read(): CatalogFilter

    suspend fun save(filter: CatalogFilter)
}

/** Magazyn filtrów w pliku ustawień [settings]. */
fun createCatalogFilterStore(settings: Settings): CatalogFilterStore = DataStoreCatalogFilterStore(settings.dataStore)

private class DataStoreCatalogFilterStore(
    private val dataStore: DataStore<Preferences>,
) : CatalogFilterStore {
    override suspend fun read(): CatalogFilter {
        val saved = dataStore.data.first()
        return CatalogFilter(
            // Nieznana nazwa (np. po zmianie nazwy w nowej wersji) znaczy „bez filtra”, a nie błąd.
            kind = saved[kindKey]?.let { name -> Kind.entries.find { it.name == name } },
            pole = saved[poleKey]?.let { name -> Pole.entries.find { it.name == name } },
            level = saved[levelKey],
        )
    }

    override suspend fun save(filter: CatalogFilter) {
        dataStore.edit { settings ->
            settings.setOrRemove(kindKey, filter.kind?.name)
            settings.setOrRemove(poleKey, filter.pole?.name)
            settings.setOrRemove(levelKey, filter.level)
        }
    }

    private fun <T> androidx.datastore.preferences.core.MutablePreferences.setOrRemove(
        key: Preferences.Key<T>,
        value: T?,
    ) {
        if (value == null) remove(key) else set(key, value)
    }

    private companion object {
        val kindKey = stringPreferencesKey("catalog_filter_kind")
        val poleKey = stringPreferencesKey("catalog_filter_pole")
        val levelKey = intPreferencesKey("catalog_filter_level")
    }
}

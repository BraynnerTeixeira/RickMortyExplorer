package br.com.rickmortyexplorer.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.rickmortyexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore by preferencesDataStore(name = "favorites")

class FavoritesRepositoryImpl(
    private val context: Context,
) : FavoritesRepository {
    private val favoriteIdsKey = stringSetPreferencesKey("character_ids")

    override fun observeFavorites(): Flow<Set<Int>> =
        context.favoritesDataStore.data.map { preferences ->
            preferences[favoriteIdsKey].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        }

    override suspend fun toggleFavorite(characterId: Int) {
        context.favoritesDataStore.edit { preferences ->
            val ids = preferences[favoriteIdsKey].orEmpty()
            val id = characterId.toString()
            preferences[favoriteIdsKey] = if (id in ids) ids - id else ids + id
        }
    }
}

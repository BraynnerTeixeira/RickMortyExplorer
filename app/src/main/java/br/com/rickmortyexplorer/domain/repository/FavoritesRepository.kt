package br.com.rickmortyexplorer.domain.repository

import br.com.rickmortyexplorer.domain.model.Character
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavorites(): Flow<List<Character>>
    suspend fun toggleFavorite(character: Character)
}

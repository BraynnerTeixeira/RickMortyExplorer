package br.com.rickmortyexplorer.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavorites(): Flow<Set<Int>>
    suspend fun toggleFavorite(characterId: Int)
}

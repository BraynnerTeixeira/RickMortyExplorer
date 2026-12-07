package br.com.rickmortyexplorer.domain.usecase

import br.com.rickmortyexplorer.domain.repository.FavoritesRepository

class ToggleFavoriteUseCase(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(characterId: Int) = repository.toggleFavorite(characterId)
}

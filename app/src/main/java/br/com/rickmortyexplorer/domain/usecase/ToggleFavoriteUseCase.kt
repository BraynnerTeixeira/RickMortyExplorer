package br.com.rickmortyexplorer.domain.usecase

import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.repository.FavoritesRepository

class ToggleFavoriteUseCase(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(character: Character) = repository.toggleFavorite(character)
}

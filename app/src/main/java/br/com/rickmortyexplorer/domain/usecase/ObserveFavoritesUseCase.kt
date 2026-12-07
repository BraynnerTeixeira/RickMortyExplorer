package br.com.rickmortyexplorer.domain.usecase

import br.com.rickmortyexplorer.domain.repository.FavoritesRepository

class ObserveFavoritesUseCase(
    private val repository: FavoritesRepository,
) {
    operator fun invoke() = repository.observeFavorites()
}

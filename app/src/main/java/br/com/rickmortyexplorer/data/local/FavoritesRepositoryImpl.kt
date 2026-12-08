package br.com.rickmortyexplorer.data.local

import br.com.rickmortyexplorer.data.mapper.toFavorite
import br.com.rickmortyexplorer.data.mapper.toModel
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.map

class FavoritesRepositoryImpl(
    private val dao: FavoriteCharacterDao,
) : FavoritesRepository {
    override fun observeFavorites() = dao.observeFavorites().map { favorites ->
        favorites.map { it.toModel() }
    }

    override suspend fun toggleFavorite(character: Character) {
        dao.toggle(character.toFavorite())
    }
}

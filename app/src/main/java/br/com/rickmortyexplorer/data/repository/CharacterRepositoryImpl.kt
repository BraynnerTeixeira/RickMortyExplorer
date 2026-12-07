package br.com.rickmortyexplorer.data.repository

import br.com.rickmortyexplorer.data.mapper.toModel
import br.com.rickmortyexplorer.data.network.CharacterNetwork
import br.com.rickmortyexplorer.domain.model.CharacterPage
import br.com.rickmortyexplorer.domain.repository.CharacterRepository
import retrofit2.HttpException

class CharacterRepositoryImpl(
    private val network: CharacterNetwork,
) : CharacterRepository {
    override suspend fun getCharacters(page: Int, name: String?): CharacterPage {
        return try {
            network.getCharacters(page, name).toModel()
        } catch (exception: HttpException) {
            if (exception.code() == 404 && page == 1 && !name.isNullOrBlank()) {
                CharacterPage(characters = emptyList(), hasNextPage = false)
            } else {
                throw exception
            }
        }
    }
}

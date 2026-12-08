package br.com.rickmortyexplorer.domain.usecase

import br.com.rickmortyexplorer.domain.model.CharacterPage
import br.com.rickmortyexplorer.domain.model.CharacterStatus
import br.com.rickmortyexplorer.domain.repository.CharacterRepository

class GetCharactersUseCase(
    private val repository: CharacterRepository,
) {
    suspend operator fun invoke(
        page: Int,
        name: String? = null,
        status: CharacterStatus = CharacterStatus.ALL,
        restoreLastCache: Boolean = false,
    ): CharacterPage = repository.getCharacters(page, name, status, restoreLastCache)
}

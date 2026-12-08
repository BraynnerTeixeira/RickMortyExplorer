package br.com.rickmortyexplorer.domain.repository

import br.com.rickmortyexplorer.domain.model.CharacterPage
import br.com.rickmortyexplorer.domain.model.CharacterStatus

interface CharacterRepository {
    suspend fun getCharacters(
        page: Int,
        name: String? = null,
        status: CharacterStatus = CharacterStatus.ALL,
        restoreLastCache: Boolean = false,
    ): CharacterPage
}

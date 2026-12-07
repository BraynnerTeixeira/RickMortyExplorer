package br.com.rickmortyexplorer.domain.repository

import br.com.rickmortyexplorer.domain.model.CharacterPage

interface CharacterRepository {
    suspend fun getCharacters(page: Int, name: String? = null): CharacterPage
}

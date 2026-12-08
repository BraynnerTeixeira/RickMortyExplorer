package br.com.rickmortyexplorer.domain.model

data class CharacterPage(
    val characters: List<Character>,
    val hasNextPage: Boolean,
    val isFromCache: Boolean = false,
    val cachedName: String? = null,
    val cachedStatus: CharacterStatus = CharacterStatus.ALL,
)

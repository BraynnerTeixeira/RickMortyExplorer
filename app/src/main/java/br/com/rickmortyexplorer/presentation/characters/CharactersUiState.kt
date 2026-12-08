package br.com.rickmortyexplorer.presentation.characters

import br.com.rickmortyexplorer.domain.model.Character

sealed interface CharactersUiState {
    data object Loading : CharactersUiState

    data object Error : CharactersUiState

    data class Success(
        val characters: List<Character>,
        val hasNextPage: Boolean,
        val isFromCache: Boolean = false,
        val cachedName: String? = null,
        val isLoadingMore: Boolean = false,
        val hasPaginationError: Boolean = false,
    ) : CharactersUiState
}

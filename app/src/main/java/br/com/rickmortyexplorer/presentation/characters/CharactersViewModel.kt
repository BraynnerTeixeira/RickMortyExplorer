package br.com.rickmortyexplorer.presentation.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.rickmortyexplorer.domain.usecase.GetCharactersUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharactersViewModel(
    private val getCharacters: GetCharactersUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadCharacters()
    }

    private fun loadCharacters() {
        viewModelScope.launch {
            try {
                val result = getCharacters(page = 1)
                _uiState.value = CharactersUiState.Success(result.characters)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = CharactersUiState.Error
            }
        }
    }
}

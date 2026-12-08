package br.com.rickmortyexplorer.presentation.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.rickmortyexplorer.domain.model.CharacterStatus
import br.com.rickmortyexplorer.domain.usecase.GetCharactersUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class CharactersViewModel(
    private val getCharacters: GetCharactersUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedStatus = MutableStateFlow(CharacterStatus.ALL)
    val selectedStatus = _selectedStatus.asStateFlow()

    private var currentPage = 1
    private var request: Job? = null

    init {
        loadCharacters(restoreLastCache = true)
    }

    fun search(query: String) {
        if (_searchQuery.value == query) return
        _searchQuery.value = query
        loadCharacters(debounce = true)
    }

    fun selectStatus(status: CharacterStatus) {
        if (_selectedStatus.value == status) return
        _selectedStatus.value = status
        loadCharacters()
    }

    fun retry() {
        loadCharacters()
    }

    fun loadNextPage() {
        val state = _uiState.value as? CharactersUiState.Success ?: return
        if (!state.hasNextPage || state.isLoadingMore) return

        _uiState.value = state.copy(isLoadingMore = true, hasPaginationError = false)
        val nextPage = currentPage + 1
        val query = _searchQuery.value.trim().ifEmpty { null }
        val status = _selectedStatus.value

        request = viewModelScope.launch {
            try {
                val result = getCharacters(page = nextPage, name = query, status = status)
                ensureActive()
                currentPage = nextPage
                _uiState.value = state.copy(
                    characters = state.characters + result.characters,
                    hasNextPage = result.hasNextPage,
                    isLoadingMore = false,
                    hasPaginationError = false,
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ensureActive()
                _uiState.value = state.copy(hasPaginationError = true)
            }
        }
    }

    private fun loadCharacters(debounce: Boolean = false, restoreLastCache: Boolean = false) {
        request?.cancel()
        currentPage = 1
        _uiState.value = CharactersUiState.Loading
        val query = _searchQuery.value.trim().ifEmpty { null }
        val status = _selectedStatus.value

        request = viewModelScope.launch {
            try {
                if (debounce) delay(350.milliseconds)
                val result = getCharacters(page = 1, name = query, status = status, restoreLastCache = restoreLastCache)
                ensureActive()
                if (result.isFromCache) {
                    _searchQuery.value = result.cachedName.orEmpty()
                    _selectedStatus.value = result.cachedStatus
                }
                _uiState.value = CharactersUiState.Success(
                    characters = result.characters,
                    hasNextPage = result.hasNextPage,
                    isFromCache = result.isFromCache,
                    cachedName = result.cachedName,
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ensureActive()
                _uiState.value = CharactersUiState.Error
            }
        }
    }
}

package br.com.rickmortyexplorer.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.usecase.ObserveFavoritesUseCase
import br.com.rickmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class FavoritesViewModel(
    private val observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {
    private val _favorites = MutableStateFlow<List<Character>?>(null)
    val favorites = _favorites.asStateFlow()

    private val _errors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val errors = _errors.asSharedFlow()

    init {
        viewModelScope.launch {
            observeFavorites()
                .retryWhen { cause, _ ->
                    if (cause is Exception && cause !is CancellationException) {
                        _favorites.value = null
                        _errors.emit(Unit)
                        delay(5000.milliseconds)
                        true
                    } else {
                        false
                    }
                }
                .catch { _errors.emit(Unit) }
                .collect { _favorites.value = it }
        }
    }

    fun toggle(character: Character) {
        if (_favorites.value == null) return
        viewModelScope.launch {
            try {
                toggleFavorite(character)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _errors.emit(Unit)
            }
        }
    }
}

package br.com.rickmortyexplorer.presentation.favorites

import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.repository.FavoritesRepository
import br.com.rickmortyexplorer.domain.usecase.ObserveFavoritesUseCase
import br.com.rickmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import br.com.rickmortyexplorer.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun observesSavedFavoritesAndUpdatesWhenToggled() = runTest {
        val repository = FakeFavoritesRepository(listOf(rick))
        val viewModel = createViewModel(repository)

        assertNull(viewModel.favorites.value)
        runCurrent()
        assertEquals(listOf(rick), viewModel.favorites.value)

        viewModel.toggle(morty)
        runCurrent()
        assertEquals(listOf(rick, morty), viewModel.favorites.value)

        viewModel.toggle(rick)
        runCurrent()
        assertEquals(listOf(morty), viewModel.favorites.value)
    }

    @Test
    fun toggleIsIgnoredUntilFavoritesAreLoaded() = runTest {
        val repository = FakeFavoritesRepository(emptyList())
        val viewModel = createViewModel(repository)
        viewModel.toggle(rick)
        runCurrent()

        assertEquals(emptyList<Character>(), viewModel.favorites.value)
        assertEquals(0, repository.toggleCount)
    }

    @Test
    fun failedWriteReportsErrorAndKeepsExistingFavorites() = runTest {
        val repository = FakeFavoritesRepository(listOf(rick))
        repository.failWrite = true
        val viewModel = createViewModel(repository)
        runCurrent()
        val error = backgroundScope.async(UnconfinedTestDispatcher(testScheduler)) { viewModel.errors.first() }

        viewModel.toggle(morty)
        runCurrent()

        assertEquals(Unit, error.await())
        assertEquals(listOf(rick), viewModel.favorites.value)
    }

    @Test
    fun failedReadReportsErrorAndRetries() = runTest {
        val repository = FakeFavoritesRepository(listOf(rick))
        repository.failReads = 1
        val viewModel = createViewModel(repository)
        val error = backgroundScope.async(UnconfinedTestDispatcher(testScheduler)) { viewModel.errors.first() }

        runCurrent()
        assertEquals(Unit, error.await())
        assertNull(viewModel.favorites.value)

        advanceTimeBy(5000.milliseconds)
        runCurrent()
        assertEquals(listOf(rick), viewModel.favorites.value)
    }

    private val rick = Character(1, "Rick", "rick.jpg", "Alive", "Human", "Male", "Earth", "Earth")
    private val morty = Character(2, "Morty", "morty.jpg", "Alive", "Human", "Male", "Earth", "Earth")

    private fun createViewModel(repository: FavoritesRepository) =
        FavoritesViewModel(ObserveFavoritesUseCase(repository), ToggleFavoriteUseCase(repository))

    private class FakeFavoritesRepository(initial: List<Character>) : FavoritesRepository {
        private val ids = MutableStateFlow(initial)
        var failWrite = false
        var failReads = 0
        var toggleCount = 0

        override fun observeFavorites(): Flow<List<Character>> = kotlinx.coroutines.flow.flow {
            if (failReads > 0) {
                failReads--
                throw IOException()
            }
            ids.collect { emit(it) }
        }

        override suspend fun toggleFavorite(character: Character) {
            toggleCount++
            if (failWrite) throw IOException()
            ids.value = if (ids.value.any { it.id == character.id }) ids.value.filterNot { it.id == character.id } else ids.value + character
        }
    }
}

package br.com.rickmortyexplorer.presentation.favorites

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
        val repository = FakeFavoritesRepository(setOf(1))
        val viewModel = createViewModel(repository)

        assertNull(viewModel.favoriteIds.value)
        runCurrent()
        assertEquals(setOf(1), viewModel.favoriteIds.value)

        viewModel.toggle(2)
        runCurrent()
        assertEquals(setOf(1, 2), viewModel.favoriteIds.value)

        viewModel.toggle(1)
        runCurrent()
        assertEquals(setOf(2), viewModel.favoriteIds.value)
    }

    @Test
    fun toggleIsIgnoredUntilFavoritesAreLoaded() = runTest {
        val repository = FakeFavoritesRepository(emptySet())
        val viewModel = createViewModel(repository)
        viewModel.toggle(1)
        runCurrent()

        assertEquals(emptySet<Int>(), viewModel.favoriteIds.value)
        assertEquals(0, repository.toggleCount)
    }

    @Test
    fun failedWriteReportsErrorAndKeepsExistingFavorites() = runTest {
        val repository = FakeFavoritesRepository(setOf(1))
        repository.failWrite = true
        val viewModel = createViewModel(repository)
        runCurrent()
        val error = backgroundScope.async(UnconfinedTestDispatcher(testScheduler)) { viewModel.errors.first() }

        viewModel.toggle(2)
        runCurrent()

        assertEquals(Unit, error.await())
        assertEquals(setOf(1), viewModel.favoriteIds.value)
    }

    @Test
    fun failedReadReportsErrorAndRetries() = runTest {
        val repository = FakeFavoritesRepository(setOf(1))
        repository.failReads = 1
        val viewModel = createViewModel(repository)
        val error = backgroundScope.async(UnconfinedTestDispatcher(testScheduler)) { viewModel.errors.first() }

        runCurrent()
        assertEquals(Unit, error.await())
        assertNull(viewModel.favoriteIds.value)

        advanceTimeBy(5000.milliseconds)
        runCurrent()
        assertEquals(setOf(1), viewModel.favoriteIds.value)
    }

    private fun createViewModel(repository: FavoritesRepository) =
        FavoritesViewModel(ObserveFavoritesUseCase(repository), ToggleFavoriteUseCase(repository))

    private class FakeFavoritesRepository(initial: Set<Int>) : FavoritesRepository {
        private val ids = MutableStateFlow(initial)
        var failWrite = false
        var failReads = 0
        var toggleCount = 0

        override fun observeFavorites(): Flow<Set<Int>> = kotlinx.coroutines.flow.flow {
            if (failReads > 0) {
                failReads--
                throw IOException()
            }
            ids.collect { emit(it) }
        }

        override suspend fun toggleFavorite(characterId: Int) {
            toggleCount++
            if (failWrite) throw IOException()
            ids.value = if (characterId in ids.value) ids.value - characterId else ids.value + characterId
        }
    }
}

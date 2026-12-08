package br.com.rickmortyexplorer.presentation.characters

import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.model.CharacterPage
import br.com.rickmortyexplorer.domain.model.CharacterStatus
import br.com.rickmortyexplorer.domain.repository.CharacterRepository
import br.com.rickmortyexplorer.domain.usecase.GetCharactersUseCase
import br.com.rickmortyexplorer.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class CharactersViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialLoadShowsLoadingThenCharacters() = runTest {
        val repository = FakeCharacterRepository { CharacterPage(listOf(rick), true) }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))

        assertEquals(CharactersUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(CharactersUiState.Success(listOf(rick), hasNextPage = true), viewModel.uiState.value)
        assertEquals(listOf(Request(1, null, CharacterStatus.ALL, true)), repository.requests)
    }

    @Test
    fun initialFailureCanBeRetried() = runTest {
        var fails = true
        val repository = FakeCharacterRepository {
            if (fails) throw IOException()
            CharacterPage(listOf(rick), false)
        }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()
        assertEquals(CharactersUiState.Error, viewModel.uiState.value)

        fails = false
        viewModel.retry()
        assertEquals(CharactersUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(CharactersUiState.Success(listOf(rick), false), viewModel.uiState.value)
    }

    @Test
    fun searchWaitsForTypingToStopAndUsesLatestName() = runTest {
        val repository = FakeCharacterRepository { CharacterPage(listOf(rick), false) }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()

        viewModel.search("Ri")
        advanceTimeBy(200.milliseconds)
        viewModel.search("Rick")
        advanceTimeBy(349.milliseconds)
        runCurrent()
        assertEquals(1, repository.requests.size)

        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertEquals("Rick", repository.requests.last().name)
        assertEquals(2, repository.requests.size)
    }

    @Test
    fun statusFilterKeepsSearchAndRestartsAtFirstPage() = runTest {
        val repository = FakeCharacterRepository { CharacterPage(listOf(rick), true) }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()
        viewModel.search(" Rick ")
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        viewModel.selectStatus(CharacterStatus.DEAD)
        advanceUntilIdle()

        assertEquals(Request(1, "Rick", CharacterStatus.DEAD, false), repository.requests.last())
        assertEquals(CharacterStatus.DEAD, viewModel.selectedStatus.value)
    }

    @Test
    fun nextPageIsAppendedOnceAndStopsAtLastPage() = runTest {
        val repository = FakeCharacterRepository { request ->
            if (request.page == 1) CharacterPage(listOf(rick), true)
            else CharacterPage(listOf(morty), false)
        }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()

        viewModel.loadNextPage()
        viewModel.loadNextPage()
        assertTrue((viewModel.uiState.value as CharactersUiState.Success).isLoadingMore)
        advanceUntilIdle()
        viewModel.loadNextPage()

        val state = viewModel.uiState.value as CharactersUiState.Success
        assertEquals(listOf(rick, morty), state.characters)
        assertFalse(state.hasNextPage)
        assertEquals(listOf(1, 2), repository.requests.map { it.page })
    }

    @Test
    fun failedNextPageKeepsExistingListAndCanRetry() = runTest {
        var failNextPage = true
        val repository = FakeCharacterRepository { request ->
            if (request.page == 1) CharacterPage(listOf(rick), true)
            else if (failNextPage) throw IOException()
            else CharacterPage(listOf(morty), false)
        }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()
        viewModel.loadNextPage()
        advanceUntilIdle()

        val failed = viewModel.uiState.value as CharactersUiState.Success
        assertEquals(listOf(rick), failed.characters)
        assertTrue(failed.hasPaginationError)

        failNextPage = false
        viewModel.loadNextPage()
        advanceUntilIdle()
        val recovered = viewModel.uiState.value as CharactersUiState.Success
        assertEquals(listOf(rick, morty), recovered.characters)
        assertFalse(recovered.hasPaginationError)
        assertEquals(listOf(1, 2, 2), repository.requests.map { it.page })
    }

    @Test
    fun previousPageCannotOverwriteNewSearch() = runTest {
        val oldPage = CompletableDeferred<CharacterPage>()
        val repository = FakeCharacterRepository { request ->
            when {
                request.page == 2 -> withContext(NonCancellable) { oldPage.await() }
                request.name == "Morty" -> CharacterPage(listOf(morty), false)
                else -> CharacterPage(listOf(rick), true)
            }
        }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()
        viewModel.loadNextPage()
        runCurrent()

        viewModel.search("Morty")
        advanceTimeBy(350.milliseconds)
        runCurrent()
        oldPage.complete(CharacterPage(listOf(rick), false))
        advanceUntilIdle()

        assertEquals(CharactersUiState.Success(listOf(morty), false), viewModel.uiState.value)
    }

    @Test
    fun cacheRestoresSearchAndStatusWithoutPagination() = runTest {
        val repository = FakeCharacterRepository {
            CharacterPage(listOf(rick), false, isFromCache = true, cachedName = "Rick", cachedStatus = CharacterStatus.DEAD)
        }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()

        assertEquals("Rick", viewModel.searchQuery.value)
        assertEquals(CharacterStatus.DEAD, viewModel.selectedStatus.value)
        val state = viewModel.uiState.value as CharactersUiState.Success
        assertTrue(state.isFromCache)
        assertFalse(state.hasNextPage)
        viewModel.loadNextPage()
        assertEquals(1, repository.requests.size)
    }

    @Test
    fun emptySearchResultIsSuccessWithEmptyList() = runTest {
        val repository = FakeCharacterRepository { CharacterPage(emptyList(), false) }
        val viewModel = CharactersViewModel(GetCharactersUseCase(repository))
        advanceUntilIdle()

        assertEquals(CharactersUiState.Success(emptyList(), false), viewModel.uiState.value)
    }

    private data class Request(
        val page: Int,
        val name: String?,
        val status: CharacterStatus,
        val restoreLastCache: Boolean,
    )

    private class FakeCharacterRepository(
        private val response: suspend (Request) -> CharacterPage,
    ) : CharacterRepository {
        val requests = mutableListOf<Request>()

        override suspend fun getCharacters(
            page: Int,
            name: String?,
            status: CharacterStatus,
            restoreLastCache: Boolean,
        ): CharacterPage {
            val request = Request(page, name, status, restoreLastCache)
            requests.add(request)
            return response(request)
        }
    }

    private companion object {
        val rick = Character(1, "Rick", "", "Alive", "Human", "Male", "Earth", "Earth")
        val morty = Character(2, "Morty", "", "Alive", "Human", "Male", "Earth", "Earth")
    }
}

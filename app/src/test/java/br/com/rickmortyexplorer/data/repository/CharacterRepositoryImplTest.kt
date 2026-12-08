package br.com.rickmortyexplorer.data.repository

import br.com.rickmortyexplorer.data.local.CachedCharacter
import br.com.rickmortyexplorer.data.local.CachedQuery
import br.com.rickmortyexplorer.data.local.CharacterCache
import br.com.rickmortyexplorer.data.local.CharacterCacheDao
import br.com.rickmortyexplorer.data.network.CharacterNetwork
import br.com.rickmortyexplorer.data.response.CharacterPageResponse
import br.com.rickmortyexplorer.data.response.CharacterResponse
import br.com.rickmortyexplorer.data.response.LocationResponse
import br.com.rickmortyexplorer.data.response.PageInfoResponse
import br.com.rickmortyexplorer.domain.model.CharacterStatus
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CharacterRepositoryImplTest {
    @Test
    fun onlineResponseIsMappedAndSavedWithFilters() = runTest {
        val network = FakeNetwork { CharacterPageResponse(PageInfoResponse("next"), listOf(response)) }
        val cache = FakeCache()
        val repository = CharacterRepositoryImpl(network, cache)

        val result = repository.getCharacters(1, "Rick", CharacterStatus.ALIVE, false)

        assertEquals("Earth", result.characters.single().origin)
        assertTrue(result.hasNextPage)
        assertFalse(result.isFromCache)
        assertEquals("alive", network.status)
        assertEquals(CachedQuery(name = "Rick", status = "ALIVE", lastPage = 1), cache.savedQuery)
        assertEquals(1, cache.savedCharacters.single().id)
    }

    @Test
    fun connectionFailureRestoresSavedQueryOnInitialLoad() = runTest {
        val cache = FakeCache(savedCache = CharacterCache(
            query = CachedQuery(name = "Rick", status = "DEAD", lastPage = 2),
            characters = listOf(cachedCharacter),
        ))
        val repository = CharacterRepositoryImpl(FakeNetwork { throw IOException() }, cache)

        val result = repository.getCharacters(1, null, CharacterStatus.ALL, true)

        assertTrue(result.isFromCache)
        assertFalse(result.hasNextPage)
        assertEquals("Rick", result.cachedName)
        assertEquals(CharacterStatus.DEAD, result.cachedStatus)
        assertEquals("Rick", result.characters.single().name)
    }

    @Test
    fun connectionFailureDoesNotUseCacheFromDifferentFilter() = runTest {
        val cache = FakeCache(savedCache = CharacterCache(
            query = CachedQuery(name = "Rick", status = "DEAD", lastPage = 1),
            characters = listOf(cachedCharacter),
        ))
        val repository = CharacterRepositoryImpl(FakeNetwork { throw IOException() }, cache)

        try {
            repository.getCharacters(1, "Morty", CharacterStatus.ALIVE, false)
            fail("Deveria manter o erro de conexão quando o cache não corresponde à busca")
        } catch (_: IOException) {
        }
    }

    @Test
    fun connectionFailureOnLaterPageDoesNotReplaceListWithCache() = runTest {
        val cache = FakeCache(savedCache = CharacterCache(
            query = CachedQuery(name = null, status = "ALL", lastPage = 1),
            characters = listOf(cachedCharacter),
        ))
        val repository = CharacterRepositoryImpl(FakeNetwork { throw IOException() }, cache)

        try {
            repository.getCharacters(2, null, CharacterStatus.ALL, false)
            fail("A falha da próxima página deve ser informada à ViewModel")
        } catch (_: IOException) {
        }
    }

    @Test
    fun filteredNotFoundIsAnEmptyResult() = runTest {
        val network = FakeNetwork {
            throw HttpException(Response.error<Any>(404, "".toResponseBody("application/json".toMediaType())))
        }
        val repository = CharacterRepositoryImpl(network, FakeCache())

        val result = repository.getCharacters(1, "missing", CharacterStatus.DEAD, false)

        assertTrue(result.characters.isEmpty())
        assertFalse(result.hasNextPage)
        assertFalse(result.isFromCache)
    }

    @Test
    fun cacheWriteFailureDoesNotHideSuccessfulNetworkResult() = runTest {
        val network = FakeNetwork { CharacterPageResponse(PageInfoResponse(null), listOf(response)) }
        val repository = CharacterRepositoryImpl(network, FakeCache(failWrite = true))

        val result = repository.getCharacters(1, null, CharacterStatus.ALL, false)

        assertEquals("Rick", result.characters.single().name)
        assertFalse(result.isFromCache)
    }

    private class FakeNetwork(
        private val response: suspend () -> CharacterPageResponse,
    ) : CharacterNetwork {
        var status: String? = null

        override suspend fun getCharacters(page: Int, name: String?, status: String?): CharacterPageResponse {
            this.status = status
            return response()
        }
    }

    private class FakeCache(
        private val savedCache: CharacterCache? = null,
        private val failWrite: Boolean = false,
    ) : CharacterCacheDao() {
        var savedQuery: CachedQuery? = null
        var savedCharacters: List<CachedCharacter> = emptyList()

        override suspend fun readCache(): CharacterCache? = savedCache

        override suspend fun savePage(query: CachedQuery, characters: List<CachedCharacter>) {
            if (failWrite) throw IOException()
            savedQuery = query
            savedCharacters = characters
        }

        override suspend fun getQuery(): CachedQuery = error("Não utilizado")
        override suspend fun getCharacters(): List<CachedCharacter> = error("Não utilizado")
        override suspend fun clearCharacters() = error("Não utilizado")
        override suspend fun insertCharacters(characters: List<CachedCharacter>) = error("Não utilizado")
        override suspend fun insertQuery(query: CachedQuery) = error("Não utilizado")
    }

    private companion object {
        val response = CharacterResponse(
            id = 1,
            name = "Rick",
            image = "image",
            status = "Alive",
            species = "Human",
            gender = "Male",
            origin = LocationResponse("Earth"),
            location = LocationResponse("Citadel"),
        )
        val cachedCharacter = CachedCharacter(
            id = 1,
            position = 1000,
            name = "Rick",
            image = "image",
            status = "Dead",
            species = "Human",
            gender = "Male",
            origin = "Earth",
            location = "Citadel",
        )
    }
}

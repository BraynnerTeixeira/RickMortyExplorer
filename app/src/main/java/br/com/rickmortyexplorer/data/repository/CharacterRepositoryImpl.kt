package br.com.rickmortyexplorer.data.repository

import br.com.rickmortyexplorer.data.local.CachedQuery
import br.com.rickmortyexplorer.data.local.CharacterCacheDao
import br.com.rickmortyexplorer.data.mapper.toCache
import br.com.rickmortyexplorer.data.mapper.toModel
import br.com.rickmortyexplorer.data.network.CharacterNetwork
import br.com.rickmortyexplorer.domain.model.CharacterPage
import br.com.rickmortyexplorer.domain.model.CharacterStatus
import br.com.rickmortyexplorer.domain.repository.CharacterRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class CharacterRepositoryImpl(
    private val network: CharacterNetwork,
    private val cache: CharacterCacheDao,
) : CharacterRepository {
    override suspend fun getCharacters(
        page: Int,
        name: String?,
        status: CharacterStatus,
        restoreLastCache: Boolean,
    ): CharacterPage {
        val statusValue = when (status) {
            CharacterStatus.ALL -> null
            CharacterStatus.ALIVE -> "alive"
            CharacterStatus.DEAD -> "dead"
            CharacterStatus.UNKNOWN -> "unknown"
        }

        val result = try {
            network.getCharacters(page, name, statusValue).toModel()
        } catch (exception: HttpException) {
            if (exception.code() == 404 && page == 1 && (!name.isNullOrBlank() || status != CharacterStatus.ALL)) {
                CharacterPage(characters = emptyList(), hasNextPage = false)
            } else {
                throw exception
            }
        } catch (exception: IOException) {
            if (page != 1) throw exception
            val saved = try {
                cache.readCache()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                null
            } ?: throw exception

            if (!restoreLastCache && (saved.query.name != name || saved.query.status != status.name)) {
                throw exception
            }
            return CharacterPage(
                characters = saved.characters.map { it.toModel() },
                hasNextPage = false,
                isFromCache = true,
                cachedName = saved.query.name,
                cachedStatus = CharacterStatus.valueOf(saved.query.status),
            )
        }

        try {
            cache.savePage(
                query = CachedQuery(name = name, status = status.name, lastPage = page),
                characters = result.characters.mapIndexed { index, character ->
                    character.toCache(position = page * 1000 + index)
                },
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
        }

        return result
    }
}

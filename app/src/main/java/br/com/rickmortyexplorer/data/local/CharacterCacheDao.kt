package br.com.rickmortyexplorer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

data class CharacterCache(
    val query: CachedQuery,
    val characters: List<CachedCharacter>,
)

@Dao
abstract class CharacterCacheDao {
    @Query("SELECT * FROM cached_query WHERE id = 0")
    protected abstract suspend fun getQuery(): CachedQuery?

    @Query("SELECT * FROM cached_characters ORDER BY position")
    protected abstract suspend fun getCharacters(): List<CachedCharacter>

    @Query("DELETE FROM cached_characters")
    protected abstract suspend fun clearCharacters()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertCharacters(characters: List<CachedCharacter>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertQuery(query: CachedQuery)

    @Transaction
    open suspend fun readCache(): CharacterCache? {
        val query = getQuery() ?: return null
        return CharacterCache(query, getCharacters())
    }

    @Transaction
    open suspend fun savePage(query: CachedQuery, characters: List<CachedCharacter>) {
        if (query.lastPage == 1) {
            clearCharacters()
        } else {
            val previous = getQuery()
            if (previous == null || previous.name != query.name ||
                previous.status != query.status || previous.lastPage != query.lastPage - 1
            ) return
        }
        insertCharacters(characters)
        insertQuery(query)
    }
}

package br.com.rickmortyexplorer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FavoriteCharacterDao {
    @Query("SELECT * FROM favorite_characters ORDER BY name COLLATE NOCASE")
    abstract fun observeFavorites(): Flow<List<FavoriteCharacter>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_characters WHERE id = :id)")
    protected abstract suspend fun isFavorite(id: Int): Boolean

    @Insert
    protected abstract suspend fun insert(character: FavoriteCharacter)

    @Query("DELETE FROM favorite_characters WHERE id = :id")
    protected abstract suspend fun delete(id: Int)

    @Transaction
    open suspend fun toggle(character: FavoriteCharacter) {
        if (isFavorite(character.id)) delete(character.id) else insert(character)
    }
}

package br.com.rickmortyexplorer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CachedCharacter::class, CachedQuery::class, FavoriteCharacter::class],
    version = 1,
    exportSchema = false,
)
abstract class CharacterDatabase : RoomDatabase() {
    abstract fun characterCacheDao(): CharacterCacheDao
    abstract fun favoriteCharacterDao(): FavoriteCharacterDao
}

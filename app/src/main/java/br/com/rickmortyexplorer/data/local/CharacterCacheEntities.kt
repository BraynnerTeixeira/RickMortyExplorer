package br.com.rickmortyexplorer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_characters")
data class CachedCharacter(
    @PrimaryKey val id: Int,
    val position: Int,
    val name: String,
    val image: String,
    val status: String,
    val species: String,
    val gender: String,
    val origin: String,
    val location: String,
)

@Entity(tableName = "cached_query")
data class CachedQuery(
    @PrimaryKey val id: Int = 0,
    val name: String?,
    val status: String,
    val lastPage: Int,
)

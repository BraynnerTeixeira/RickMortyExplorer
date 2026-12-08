package br.com.rickmortyexplorer.di

import androidx.room.Room
import br.com.rickmortyexplorer.data.local.CharacterDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), CharacterDatabase::class.java, "characters.db").build()
    }
    single { get<CharacterDatabase>().characterCacheDao() }
    single { get<CharacterDatabase>().favoriteCharacterDao() }
}

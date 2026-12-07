package br.com.rickmortyexplorer.di

import br.com.rickmortyexplorer.data.local.FavoritesRepositoryImpl
import br.com.rickmortyexplorer.domain.repository.FavoritesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val favoritesModule = module {
    single<FavoritesRepository> { FavoritesRepositoryImpl(androidContext()) }
}

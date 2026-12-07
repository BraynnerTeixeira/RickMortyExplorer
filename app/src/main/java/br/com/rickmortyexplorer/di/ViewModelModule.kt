package br.com.rickmortyexplorer.di

import br.com.rickmortyexplorer.presentation.characters.CharactersViewModel
import br.com.rickmortyexplorer.presentation.favorites.FavoritesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { CharactersViewModel(get()) }
    viewModel { FavoritesViewModel(get(), get()) }
}

package br.com.rickmortyexplorer.di

import br.com.rickmortyexplorer.domain.usecase.GetCharactersUseCase
import br.com.rickmortyexplorer.domain.usecase.ObserveFavoritesUseCase
import br.com.rickmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetCharactersUseCase(get()) }
    factory { ObserveFavoritesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
}

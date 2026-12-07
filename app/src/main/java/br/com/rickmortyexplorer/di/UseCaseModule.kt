package br.com.rickmortyexplorer.di

import br.com.rickmortyexplorer.domain.usecase.GetCharactersUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetCharactersUseCase(get()) }
}

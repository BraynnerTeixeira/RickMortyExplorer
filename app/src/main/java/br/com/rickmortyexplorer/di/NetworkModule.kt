package br.com.rickmortyexplorer.di

import br.com.rickmortyexplorer.data.network.CharacterNetwork
import br.com.rickmortyexplorer.data.repository.CharacterRepositoryImpl
import br.com.rickmortyexplorer.domain.repository.CharacterRepository
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://rickandmortyapi.com/api/"

val networkModule = module {
    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<CharacterRepository> { CharacterRepositoryImpl(get(), get()) }

    single<CharacterNetwork> {
        get<Retrofit>().create(CharacterNetwork::class.java)
    }
}

package br.com.rickmortyexplorer.di

import br.com.rickmortyexplorer.data.network.CharacterNetwork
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

    single<CharacterNetwork> {
        get<Retrofit>().create(CharacterNetwork::class.java)
    }
}

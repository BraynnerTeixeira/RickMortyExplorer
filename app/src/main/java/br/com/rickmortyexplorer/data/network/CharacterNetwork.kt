package br.com.rickmortyexplorer.data.network

import br.com.rickmortyexplorer.data.response.CharacterPageResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface CharacterNetwork {
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
    ): CharacterPageResponse
}

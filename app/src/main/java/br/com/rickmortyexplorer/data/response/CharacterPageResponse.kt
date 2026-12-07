package br.com.rickmortyexplorer.data.response

data class CharacterPageResponse(
    val info: PageInfoResponse,
    val results: List<CharacterResponse>,
)

data class PageInfoResponse(
    val next: String?,
)

data class CharacterResponse(
    val id: Int,
    val name: String,
    val image: String,
    val status: String,
    val species: String,
    val gender: String,
    val origin: LocationResponse,
    val location: LocationResponse,
)

data class LocationResponse(
    val name: String,
)

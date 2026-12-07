package br.com.rickmortyexplorer.domain.model

data class Character(
    val id: Int,
    val name: String,
    val image: String,
    val status: String,
    val species: String,
    val gender: String,
    val origin: String,
    val location: String,
)

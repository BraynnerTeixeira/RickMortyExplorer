package br.com.rickmortyexplorer.data.mapper

import br.com.rickmortyexplorer.data.response.CharacterPageResponse
import br.com.rickmortyexplorer.data.response.CharacterResponse
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.model.CharacterPage

fun CharacterPageResponse.toModel(): CharacterPage =
    CharacterPage(
        characters = results.map { it.toModel() },
        hasNextPage = info.next != null,
    )

private fun CharacterResponse.toModel(): Character =
    Character(
        id = id,
        name = name,
        image = image,
        status = status,
        species = species,
        gender = gender,
        origin = origin.name,
        location = location.name,
    )

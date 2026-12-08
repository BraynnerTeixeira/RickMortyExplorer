package br.com.rickmortyexplorer.data.mapper

import br.com.rickmortyexplorer.data.local.FavoriteCharacter
import br.com.rickmortyexplorer.domain.model.Character

fun Character.toFavorite() = FavoriteCharacter(
    id = id,
    name = name,
    image = image,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
)

fun FavoriteCharacter.toModel() = Character(
    id = id,
    name = name,
    image = image,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
)

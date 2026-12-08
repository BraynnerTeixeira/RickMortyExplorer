package br.com.rickmortyexplorer.data.mapper

import br.com.rickmortyexplorer.data.local.CachedCharacter
import br.com.rickmortyexplorer.domain.model.Character

fun Character.toCache(position: Int) = CachedCharacter(
    id = id,
    position = position,
    name = name,
    image = image,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
)

fun CachedCharacter.toModel() = Character(
    id = id,
    name = name,
    image = image,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
)

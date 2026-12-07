package br.com.rickmortyexplorer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.presentation.characters.CharacterDetailScreen
import br.com.rickmortyexplorer.presentation.characters.CharactersScreen
import kotlinx.serialization.Serializable

@Serializable
private data object Characters : NavKey

@Serializable
private data class CharacterDetail(val character: Character) : NavKey

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Characters)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) backStack.removeLastOrNull()
        },
        entryProvider = entryProvider {
            entry<Characters> {
                CharactersScreen(
                    onCharacterClick = { character ->
                        backStack.add(CharacterDetail(character))
                    },
                )
            }
            entry<CharacterDetail> { destination ->
                CharacterDetailScreen(
                    character = destination.character,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}

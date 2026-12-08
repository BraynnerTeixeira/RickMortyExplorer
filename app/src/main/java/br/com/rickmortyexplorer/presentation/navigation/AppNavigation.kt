package br.com.rickmortyexplorer.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import br.com.rickmortyexplorer.R
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.presentation.characters.CharacterDetailScreen
import br.com.rickmortyexplorer.presentation.characters.CharactersScreen
import br.com.rickmortyexplorer.presentation.favorites.FavoritesScreen
import br.com.rickmortyexplorer.presentation.favorites.FavoritesViewModel
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable
private data object Characters : NavKey

@Serializable
private data object Favorites : NavKey

@Serializable
private data class CharacterDetail(val character: Character) : NavKey

@Composable
fun AppNavigation(favoritesViewModel: FavoritesViewModel = koinViewModel()) {
    val backStack = rememberNavBackStack(Characters)
    val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds = favorites.orEmpty().map { it.id }.toSet()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = stringResource(R.string.favorites_error)

    LaunchedEffect(favoritesViewModel, errorMessage) {
        favoritesViewModel.errors.collect {
            snackbarHostState.showSnackbar(errorMessage)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        favoriteIds = favoriteIds,
                        favoritesReady = favorites != null,
                        onFavoriteClick = favoritesViewModel::toggle,
                        onFavoritesClick = { backStack.add(Favorites) },
                    )
                }
                entry<Favorites> {
                    FavoritesScreen(
                        favorites = favorites,
                        onCharacterClick = { backStack.add(CharacterDetail(it)) },
                        onFavoriteClick = favoritesViewModel::toggle,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<CharacterDetail> { destination ->
                    CharacterDetailScreen(
                        character = destination.character,
                        isFavorite = destination.character.id in favoriteIds,
                        favoritesReady = favorites != null,
                        onFavoriteClick = { favoritesViewModel.toggle(destination.character) },
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
            },
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
        )
    }
}

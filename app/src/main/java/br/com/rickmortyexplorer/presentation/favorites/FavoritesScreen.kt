package br.com.rickmortyexplorer.presentation.favorites

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import br.com.rickmortyexplorer.R
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.presentation.characters.CharacterList
import br.com.rickmortyexplorer.presentation.characters.StateMessage

@Composable
fun FavoritesScreen(
    favorites: List<Character>?,
    onCharacterClick: (Character) -> Unit,
    onFavoriteClick: (Character) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.favorites_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                favorites == null -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                favorites.isEmpty() -> StateMessage(stringResource(R.string.favorites_empty))
                else -> CharacterList(
                    characters = favorites,
                    onCharacterClick = onCharacterClick,
                    favoriteIds = favorites.map { it.id }.toSet(),
                    favoritesReady = true,
                    onFavoriteClick = onFavoriteClick,
                )
            }
        }
    }
}

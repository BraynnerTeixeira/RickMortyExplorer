package br.com.rickmortyexplorer.presentation.characters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.rickmortyexplorer.R
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.presentation.favorites.FavoriteButton
import coil3.compose.AsyncImage

@Composable
fun CharacterDetailScreen(
    character: Character,
    isFavorite: Boolean,
    favoritesReady: Boolean,
    onFavoriteClick: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = character.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    FavoriteButton(
                        characterName = character.name,
                        isFavorite = isFavorite,
                        enabled = favoritesReady,
                        onClick = onFavoriteClick,
                    )
                },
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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = character.image,
                contentDescription = stringResource(R.string.character_image_description, character.name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(20.dp)),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                CharacterInformation(stringResource(R.string.character_status), character.status)
                CharacterInformation(stringResource(R.string.character_species), character.species)
                CharacterInformation(stringResource(R.string.character_gender), character.gender)
                CharacterInformation(stringResource(R.string.character_origin), character.origin)
                CharacterInformation(stringResource(R.string.character_location), character.location)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CharacterInformation(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun CharacterDetailPreview() {
    MaterialTheme {
        CharacterDetailScreen(
            character = Character(1, "Rick Sanchez", "", "Alive", "Human", "Male", "Earth", "Earth"),
            isFavorite = true,
            favoritesReady = true,
            onFavoriteClick = {},
            onBack = {},
        )
    }
}

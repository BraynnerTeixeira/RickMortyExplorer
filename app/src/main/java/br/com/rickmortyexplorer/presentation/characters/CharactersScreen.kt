package br.com.rickmortyexplorer.presentation.characters

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.rickmortyexplorer.R
import br.com.rickmortyexplorer.domain.model.Character
import br.com.rickmortyexplorer.domain.model.CharacterStatus
import br.com.rickmortyexplorer.presentation.favorites.FavoriteButton
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CharactersScreen(
    onCharacterClick: (Character) -> Unit,
    favoriteIds: Set<Int>,
    favoritesReady: Boolean,
    onFavoriteClick: (Character) -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: CharactersViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    var searchText by rememberSaveable { mutableStateOf(searchQuery) }
    val listState = rememberLazyListState()
    var resetScrollOnResult by rememberSaveable { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        if (searchText != searchQuery) viewModel.search(searchText)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            Column(modifier = Modifier.statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)) {
                Text(
                    text = stringResource(R.string.characters_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.characters_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { query ->
                            resetScrollOnResult = true
                            searchText = query
                            viewModel.search(query)
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.characters_search)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                    )
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorite_filled),
                            contentDescription = stringResource(R.string.favorites_title),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CharacterStatus.entries.forEach { status ->
                        val label = when (status) {
                            CharacterStatus.ALL -> R.string.status_all
                            CharacterStatus.ALIVE -> R.string.status_alive
                            CharacterStatus.DEAD -> R.string.status_dead
                            CharacterStatus.UNKNOWN -> R.string.status_unknown
                        }
                        FilterChip(
                            selected = status == selectedStatus,
                            onClick = {
                                if (status != selectedStatus) {
                                    resetScrollOnResult = true
                                    viewModel.selectStatus(status)
                                            }
                            },
                            label = { Text(stringResource(label)) },
                        )
                    }
                }
            }

            when (val currentState = state) {
                CharactersUiState.Loading -> CharacterListLoading()
                CharactersUiState.Error -> StateMessage(
                    message = stringResource(R.string.characters_error),
                    onRetry = viewModel::retry,
                )
                is CharactersUiState.Success -> {
                    LaunchedEffect(currentState.isFromCache, currentState.cachedName) {
                        if (currentState.isFromCache) {
                            searchText = currentState.cachedName.orEmpty()
                        }
                    }
                    if (currentState.isFromCache) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.characters_cached),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            TextButton(onClick = viewModel::retry) {
                                Text(stringResource(R.string.refresh))
                            }
                        }
                    }
                    if (currentState.characters.isEmpty()) {
                        StateMessage(stringResource(R.string.characters_empty))
                    } else {
                        LaunchedEffect(resetScrollOnResult) {
                            if (resetScrollOnResult) {
                                listState.scrollToItem(0)
                                resetScrollOnResult = false
                            }
                        }
                        LaunchedEffect(
                            listState,
                            currentState.characters.size,
                            currentState.hasNextPage,
                            currentState.isLoadingMore,
                            currentState.hasPaginationError,
                            resetScrollOnResult,
                        ) {
                            if (currentState.hasNextPage && !currentState.isLoadingMore && !currentState.hasPaginationError && !resetScrollOnResult) {
                                snapshotFlow {
                                    val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                                    lastVisible >= currentState.characters.lastIndex
                                }.distinctUntilChanged().collect { atEnd ->
                                    if (atEnd) viewModel.loadNextPage()
                                }
                            }
                        }
                        CharacterList(
                            characters = currentState.characters,
                            listState = listState,
                            isLoadingMore = currentState.isLoadingMore,
                            hasPaginationError = currentState.hasPaginationError,
                            onLoadNextPage = viewModel::loadNextPage,
                            onCharacterClick = onCharacterClick,
                            favoriteIds = favoriteIds,
                            favoritesReady = favoritesReady,
                            onFavoriteClick = onFavoriteClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CharacterList(
    characters: List<Character>,
    listState: LazyListState = rememberLazyListState(),
    isLoadingMore: Boolean = false,
    hasPaginationError: Boolean = false,
    onLoadNextPage: () -> Unit = {},
    onCharacterClick: (Character) -> Unit,
    favoriteIds: Set<Int>,
    favoritesReady: Boolean,
    onFavoriteClick: (Character) -> Unit,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(characters, key = { it.id }) { character ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onCharacterClick(character) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AsyncImage(
                    model = character.image,
                    contentDescription = stringResource(R.string.character_image_description, character.name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                )
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                FavoriteButton(
                    characterName = character.name,
                    isFavorite = character.id in favoriteIds,
                    enabled = favoritesReady,
                    onClick = { onFavoriteClick(character) },
                )
            }
        }
        if (isLoadingMore) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
        }
        if (hasPaginationError) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.characters_page_error))
                    TextButton(onClick = onLoadNextPage) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterListLoading() {
    val description = stringResource(R.string.characters_loading)
    Box(
        modifier = Modifier.fillMaxSize().semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
internal fun StateMessage(message: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        if (onRetry != null) {
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@OptIn(ExperimentalCoilApi::class)
@Preview(showBackground = true)
@Composable
private fun CharacterListPreview() {
    val previewHandler = AsyncImagePreviewHandler { ColorImage(0xFFCAC4D0.toInt()) }
    val characters = listOf(
        Character(1, "Rick Sanchez", "", "Alive", "Human", "Male", "Earth", "Earth"),
        Character(2, "Morty Smith", "", "Alive", "Human", "Male", "Earth", "Earth"),
    )
    MaterialTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
            CharacterList(characters, onCharacterClick = {}, favoriteIds = setOf(1), favoritesReady = true, onFavoriteClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StateMessagePreview() {
    MaterialTheme {
        StateMessage(stringResource(R.string.characters_error), onRetry = {})
    }
}

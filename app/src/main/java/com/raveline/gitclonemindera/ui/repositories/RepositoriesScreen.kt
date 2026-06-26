package com.raveline.gitclonemindera.ui.repositories

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.raveline.gitclonemindera.R
import com.raveline.gitclonemindera.core.result.AppError
import com.raveline.gitclonemindera.domain.model.Repository
import com.raveline.gitclonemindera.ui.components.LoadingView
import com.raveline.gitclonemindera.ui.components.MessageView
import com.raveline.gitclonemindera.ui.repositories.components.RepositoryCard
import com.raveline.gitclonemindera.ui.theme.GitCloneMinderaTheme
import com.raveline.gitclonemindera.ui.util.toMessageRes

@Composable
fun RepositoriesScreen(
    onRepositoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RepositoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RepositoriesContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::onClearQuery,
        onRefresh = viewModel::onRefresh,
        onRepositoryClick = { repoId ->
            viewModel.onRepositoryOpened(repoId)
            onRepositoryClick(repoId)
        },
        onSpinFinished = viewModel::onSpinConsumed,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RepositoriesContent(
    uiState: RepositoriesUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onRefresh: () -> Unit,
    onRepositoryClick: (Long) -> Unit,
    onSpinFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.repositories_title),
                        fontWeight = FontWeight.Bold,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LanguageSearchField(
                query = uiState.query,
                onQueryChange = onQueryChange,
                onClear = onClearQuery,
            )

            Box(modifier = Modifier.height(4.dp).fillMaxWidth()) {
                if (uiState.isSearching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            AnimatedVisibility(visible = uiState.showInlineError) {
                uiState.error?.let {
                    InlineErrorBanner(messageRes = it.toMessageRes())
                }
            }

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                AnimatedContent(
                    targetState = uiState.toScreenState(),
                    label = "ScreenStateTransition",
                    modifier = Modifier.fillMaxSize()
                ) { state ->
                    when (state) {
                        ScreenState.Loading -> LoadingView()

                        ScreenState.Error -> MessageView(
                            icon = Icons.Outlined.CloudOff,
                            title = stringResource(uiState.error!!.toMessageRes()),
                            actionLabel = stringResource(R.string.retry),
                            onAction = onRefresh,
                        )

                        ScreenState.Empty -> MessageView(
                            icon = Icons.Outlined.SearchOff,
                            title = stringResource(R.string.empty_title),
                            subtitle = stringResource(R.string.empty_subtitle),
                        )

                        ScreenState.Content -> RepositoriesGrid(
                            repositories = uiState.repositories,
                            spinRepoId = uiState.spinRepoId,
                            onRepositoryClick = onRepositoryClick,
                            onSpinFinished = onSpinFinished,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RepositoriesGrid(
    repositories: List<Repository>,
    spinRepoId: Long?,
    onRepositoryClick: (Long) -> Unit,
    onSpinFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(repositories, key = { it.id }) { repository ->
            RepositoryCard(
                repository = repository,
                onClick = { onRepositoryClick(repository.id) },
                spin = repository.id == spinRepoId,
                onSpinFinished = { onSpinFinished(repository.id) },
            )
        }
    }
}

private enum class ScreenState { Loading, Error, Empty, Content }

private fun RepositoriesUiState.toScreenState(): ScreenState = when {
    showFullScreenLoading -> ScreenState.Loading
    showFullScreenError -> ScreenState.Error
    showEmpty -> ScreenState.Empty
    else -> ScreenState.Content
}

@Composable
private fun LanguageSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(R.string.search_language_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(percent = 50),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    )
}

@Composable
private fun InlineErrorBanner(messageRes: Int) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

// --- PREVIEWS ---

@Preview(name = "Content - Light", showBackground = true)
@Preview(name = "Content - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun RepositoriesPreviewContent() {
    GitCloneMinderaTheme {
        RepositoriesContent(
            uiState = RepositoriesUiState(
                repositories = List(6) { i ->
                    Repository(
                        id = i.toLong(),
                        name = "Repo $i",
                        fullName = "owner/repo-$i",
                        description = "This is a description for repository number $i. It might be long.",
                        ownerLogin = "owner",
                        ownerAvatarUrl = "",
                        language = if (i % 2 == 0) "Kotlin" else "Java",
                        stars = 100 * i,
                        forks = 10 * i,
                        watchers = 100 * i,
                        openIssues = i,
                        updatedAt = null,
                        htmlUrl = ""
                    )
                }
            ),
            onQueryChange = {},
            onClearQuery = {},
            onRefresh = {},
            onRepositoryClick = {},
            onSpinFinished = {}
        )
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun RepositoriesPreviewLoading() {
    GitCloneMinderaTheme {
        RepositoriesContent(
            uiState = RepositoriesUiState(isInitialLoading = true),
            onQueryChange = {},
            onClearQuery = {},
            onRefresh = {},
            onRepositoryClick = {},
            onSpinFinished = {}
        )
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun RepositoriesPreviewEmpty() {
    GitCloneMinderaTheme {
        RepositoriesContent(
            uiState = RepositoriesUiState(),
            onQueryChange = {},
            onClearQuery = {},
            onRefresh = {},
            onRepositoryClick = {},
            onSpinFinished = {}
        )
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun RepositoriesPreviewError() {
    GitCloneMinderaTheme {
        RepositoriesContent(
            uiState = RepositoriesUiState(error = AppError.Network),
            onQueryChange = {},
            onClearQuery = {},
            onRefresh = {},
            onRepositoryClick = {},
            onSpinFinished = {}
        )
    }
}

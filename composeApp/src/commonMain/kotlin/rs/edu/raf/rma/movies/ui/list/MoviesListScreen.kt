package rs.edu.raf.rma.movies.ui.list

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.movies.domain.SortOption

private val DarkBackground = Color(0xFF0F0F14)
private val SurfaceDark = Color(0xFF1E1E28)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesListScreen(
    onMovieClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MoviesListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is MoviesListContract.SideEffect.NavigateToDetail -> onMovieClick(effect.imdbId)
            }
        }
    }

    var isSortMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Showtime",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = Color.White,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                actions = {
                    Button(
                        onClick = { viewModel.onEvent(MoviesListContract.UiEvent.OpenFilterSheet) },
                        colors = ButtonDefaults.buttonColors(containerColor = RedAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.padding(end = 8.dp).height(36.dp),
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Filters", modifier = Modifier.size(16.dp))
                        if (state.filters.activeCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier.size(20.dp).background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = state.filters.activeCount.toString(),
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Sort + count row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    Surface(
                        color = SurfaceDark,
                        shape = RoundedCornerShape(16.dp),
                        onClick = { isSortMenuExpanded = true },
                    ) {
                        Text(
                            text = "Sort: ${state.sortOption.label} ↓",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 13.sp,
                        )
                    }
                    DropdownMenu(
                        expanded = isSortMenuExpanded,
                        onDismissRequest = { isSortMenuExpanded = false },
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    isSortMenuExpanded = false
                                    viewModel.onEvent(MoviesListContract.UiEvent.SortChanged(option))
                                },
                            )
                        }
                    }
                }

                Text(
                    text = "${state.movies.size} movies",
                    color = Color.Gray,
                    fontSize = 12.sp,
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = RedAccent,
                        )
                    }
                    state.error != null && state.movies.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(state.error!!, color = Color.Gray, modifier = Modifier.padding(16.dp))
                            Button(
                                onClick = { viewModel.onEvent(MoviesListContract.UiEvent.Refresh) },
                                colors = ButtonDefaults.buttonColors(containerColor = RedAccent),
                            ) { Text("Retry") }
                        }
                    }
                    state.isEmpty -> {
                        Text("No movies found", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            items(state.movies, key = { it.imdbId }) { movie ->
                                MovieItem(
                                    movie = movie,
                                    onClick = { viewModel.onEvent(MoviesListContract.UiEvent.MovieClicked(movie.imdbId)) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isFilterSheetOpen) {
        FilterBottomSheet(state = state, onEvent = viewModel::onEvent)
    }
}

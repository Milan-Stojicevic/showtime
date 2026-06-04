package rs.edu.raf.rma.movies.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.movies.util.backdropUrl
import rs.edu.raf.rma.movies.util.formatMoney
import rs.edu.raf.rma.movies.util.formatVoteCount
import rs.edu.raf.rma.movies.util.imageUrl
import rs.edu.raf.rma.movies.util.posterUrl
import rs.edu.raf.rma.movies.util.profileUrl

private val PageBackground = Color(0xFF0B0B0B)
private val RedAccent = Color(0xFFE50914)

@Composable
fun MovieDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                MovieDetailContract.SideEffect.NavigateBack -> onNavigateBack()
                is MovieDetailContract.SideEffect.OpenTrailer -> uriHandler.openUri(effect.url)
            }
        }
    }

    Scaffold(containerColor = PageBackground) { padding ->
        Box(modifier = modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading && state.movie == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = RedAccent,
                    )
                }
                state.error != null && state.movie == null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(state.error!!, color = Color.Gray, modifier = Modifier.padding(16.dp))
                    }
                }
                state.movie != null -> {
                    val movie = state.movie!!
                    LazyColumn(modifier = Modifier.fillMaxSize()) {

                        // ── 1. Hero header ────────────────────────────────────
                        item {
                            Box(
                                modifier = Modifier
                                    .height(380.dp)
                                    .fillMaxWidth(),
                            ) {
                                // Backdrop
                                AsyncImage(
                                    model = backdropUrl(movie.backdropPath),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp),
                                    contentScale = ContentScale.Crop,
                                )

                                // Gradient overlay
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, PageBackground),
                                                startY = 350f,
                                            ),
                                        ),
                                )

                                // Play trailer button
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .offset(y = (-40).dp)
                                        .size(65.dp)
                                        .background(RedAccent, CircleShape)
                                        .clickable {
                                            viewModel.onEvent(MovieDetailContract.UiEvent.PlayTrailer)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Play trailer",
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp),
                                    )
                                }

                                // Poster card
                                Card(
                                    modifier = Modifier
                                        .padding(start = 16.dp, bottom = 10.dp)
                                        .size(110.dp, 165.dp)
                                        .align(Alignment.BottomStart),
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(10.dp),
                                ) {
                                    AsyncImage(
                                        model = posterUrl(movie.posterPath),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                }

                                // Title + year/runtime
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 140.dp, bottom = 25.dp, end = 16.dp),
                                ) {
                                    Text(
                                        text = movie.title,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            movie.year?.toString(),
                                            movie.runtime?.let { "$it min" },
                                        ).joinToString(" • "),
                                        color = Color.Gray,
                                        fontSize = 13.sp,
                                    )
                                }

                                // Back button
                                IconButton(
                                    onClick = { viewModel.onEvent(MovieDetailContract.UiEvent.NavigateBack) },
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .background(Color.Black.copy(alpha = 0.4f), CircleShape),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White,
                                    )
                                }
                            }
                        }

                        // ── 2. Rating ─────────────────────────────────────────
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("⭐", fontSize = 18.sp)
                                Text(
                                    text = " ${movie.imdbRating ?: "N/A"}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD700),
                                )
                                Text(
                                    text = " /10  ${formatVoteCount(movie.imdbVotes)}",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(start = 4.dp),
                                )
                            }
                        }

                        // ── 3. Genres ─────────────────────────────────────────
                        item {
                            LazyRow(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(movie.genres) { genre ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = RedAccent,
                                    ) {
                                        Text(
                                            text = genre.name,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            }
                        }

                        // ── 4. Overview ───────────────────────────────────────
                        item {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "OVERVIEW",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = movie.overview ?: "No description available.",
                                    color = Color.White,
                                    lineHeight = 20.sp,
                                )
                            }
                        }

                        // ── 5. Info cards ─────────────────────────────────────
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    "INFO",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    item { DetailInfoCard("Budget", formatMoney(movie.budget)) }
                                    item { DetailInfoCard("Revenue", formatMoney(movie.revenue)) }
                                    item { DetailInfoCard("Language", movie.language?.uppercase() ?: "N/A") }
                                }
                            }
                        }

                        // ── 6. Images ─────────────────────────────────────────
                        if (movie.images.isNotEmpty()) {
                            item {
                                Column(modifier = Modifier.padding(vertical = 16.dp)) {
                                    Text(
                                        "IMAGES",
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        items(movie.images) { imgPath ->
                                            AsyncImage(
                                                model = imageUrl(imgPath),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .size(180.dp, 100.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ── 7. Actors ─────────────────────────────────────────
                        if (movie.actors.isNotEmpty()) {
                            item {
                                Text(
                                    "ACTORS",
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            items(movie.actors) { actor ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AsyncImage(
                                            model = profileUrl(actor.profilePath),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF2A2A35)),
                                            contentScale = ContentScale.Crop,
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(
                                            text = actor.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.5.dp,
                                        color = Color.Gray.copy(alpha = 0.2f),
                                    )
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(32.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoCard(label: String, value: String) {
    Surface(
        modifier = Modifier.size(90.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A1A2E),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp),
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

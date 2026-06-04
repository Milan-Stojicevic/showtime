package rs.edu.raf.rma.movies.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val DarkBg = Color(0xFF141419)
private val InputBg = Color(0xFF2A2A35)
val RedAccent = Color(0xFFE50914)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    state: MoviesListContract.UiState,
    onEvent: (MoviesListContract.UiEvent) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = { onEvent(MoviesListContract.UiEvent.CloseFilterSheet) },
        sheetState = sheetState,
        containerColor = DarkBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Filters",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                )
                Button(
                    onClick = { onEvent(MoviesListContract.UiEvent.ClearFilters) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A35)),
                    shape = RoundedCornerShape(48),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Clear", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Search
            FilterSectionTitle("SEARCH")
            OutlinedTextField(
                value = state.editQuery,
                onValueChange = { onEvent(MoviesListContract.UiEvent.EditQueryChanged(it)) },
                placeholder = { Text("Search by title...", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = InputBg,
                    unfocusedContainerColor = InputBg,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Spacer(Modifier.height(20.dp))

            // Genre
            FilterSectionTitle("GENRE")
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.genres.forEach { genre ->
                    val isSelected = state.editGenreId == genre.id
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) RedAccent else InputBg,
                        modifier = Modifier.clickable {
                            onEvent(MoviesListContract.UiEvent.EditGenreToggled(genre.id))
                        },
                    ) {
                        Text(
                            text = genre.name,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            color = Color.White,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Year range
            FilterSectionTitle("YEAR RANGE")
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.editMinYear,
                    onValueChange = { onEvent(MoviesListContract.UiEvent.EditMinYearChanged(it)) },
                    placeholder = { Text("1920", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = InputBg, unfocusedContainerColor = InputBg,
                        unfocusedBorderColor = Color.Transparent, focusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    ),
                )
                Text(" — ", color = Color.Gray, modifier = Modifier.padding(horizontal = 8.dp))
                OutlinedTextField(
                    value = state.editMaxYear,
                    onValueChange = { onEvent(MoviesListContract.UiEvent.EditMaxYearChanged(it)) },
                    placeholder = { Text("2025", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = InputBg, unfocusedContainerColor = InputBg,
                        unfocusedBorderColor = Color.Transparent, focusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    ),
                )
            }

            Spacer(Modifier.height(20.dp))

            // Rating
            FilterSectionTitle("MINIMUM RATING")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Slider(
                    value = state.editMinRating,
                    onValueChange = {
                        onEvent(MoviesListContract.UiEvent.EditMinRatingChanged((it * 10).roundToInt() / 10f))
                    },
                    valueRange = 0f..10f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = RedAccent, activeTrackColor = RedAccent),
                )
                Spacer(Modifier.width(12.dp))
                Text("⭐ ${state.editMinRating}", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(20.dp))

            // Apply button
            val activeCount = FilterParams(
                query = state.editQuery.takeIf { it.isNotBlank() },
                genreId = state.editGenreId,
                minYear = state.editMinYear.toIntOrNull(),
                maxYear = state.editMaxYear.toIntOrNull(),
                minRating = state.editMinRating.takeIf { it > 0f },
            ).activeCount

            Button(
                onClick = { onEvent(MoviesListContract.UiEvent.ApplyFilters) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedAccent),
                shape = RoundedCornerShape(48),
            ) {
                Text(
                    text = if (activeCount > 0) "Apply ($activeCount)" else "Apply Filters",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// Needed in this file since FilterParams is used here
private data class FilterParams(
    val query: String? = null,
    val genreId: Int? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null,
    val minRating: Float? = null,
) {
    val activeCount: Int
        get() = listOfNotNull(
            query?.takeIf { it.isNotBlank() },
            genreId,
            minYear?.takeIf { it > 1920 },
            maxYear?.takeIf { it < 2025 },
            minRating?.takeIf { it > 0f },
        ).size
}

@Composable
fun FilterSectionTitle(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontWeight = FontWeight.Black,
        fontSize = 11.sp,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

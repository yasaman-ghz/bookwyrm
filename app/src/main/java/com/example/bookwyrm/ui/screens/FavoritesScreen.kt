package com.example.bookwyrm.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookwyrm.MainViewModel
import com.example.bookwyrm.data.entity.Favorite
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.bookwyrm.ui.theme.CharcoalGrey
import com.example.bookwyrm.ui.theme.EspressoBrown
import com.example.bookwyrm.ui.theme.MutedSage
import com.example.bookwyrm.ui.theme.WarmTan

@Composable
fun FavoritesScreen(
    viewModel: MainViewModel = viewModel()
) {
    val favorites by viewModel.favorites.collectAsState()

    // the favorite whose note is being edited (null = dialog closed)
    var editingFavorite by remember { mutableStateOf<Favorite?>(null) }
    var noteText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No favorites yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalGrey
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(favorites, key = { _, favorite -> favorite.id }) { index, favorite ->
                    FavoriteCard(
                        favorite = favorite,
                        displayNumber = index + 1,
                        onEditNote = {
                            noteText = favorite.note ?: ""
                            editingFavorite = favorite
                        },
                        onDelete = { viewModel.deleteFavorite(favorite) }
                    )
                }
            }
        }


        // edit note dialog
        editingFavorite?.let { favorite ->
            AlertDialog(
                onDismissRequest = { editingFavorite = null },
                title = { Text("Edit note") },
                text = {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Your note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    // a blank note is saved as null by the ViewModel
                    TextButton(onClick = {
                        viewModel.updateFavoriteNote(favorite.id, noteText)
                        editingFavorite = null
                    }) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { editingFavorite = null }) { Text("Cancel") }
                }

            )
        }
    }
}

    @SuppressLint("DiscouragedApi", "LocalContextResourcesRead")
    @Composable
    fun FavoriteCard(
        favorite: Favorite,
        onEditNote: () -> Unit,
        onDelete: () -> Unit,
        displayNumber: Int
    ) {
        // turns the drawable name stored in favorite.image into a resource id (0 if not found)
        val context = LocalContext.current
        val configuration = LocalConfiguration.current
        val imageRes = remember(favorite.image, configuration) {
            context.resources.getIdentifier(favorite.image, "drawable", context.packageName)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, WarmTan.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF9F7)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (imageRes != 0) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = favorite.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "#$displayNumber · ${favorite.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EspressoBrown,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MutedSage.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = favorite.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = EspressoBrown
                        )
                    }

                    Text(
                        text = favorite.address,
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalGrey
                    )

                    Text(
                        text = "Note: ${favorite.note ?: "(nothing yet)"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (favorite.note == null) CharcoalGrey.copy(alpha = 0.7f) else EspressoBrown
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = onEditNote,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = if (favorite.note == null) "Add note" else "Edit note",
                                color = WarmTan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = onDelete,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Delete",
                                color = CharcoalGrey.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }

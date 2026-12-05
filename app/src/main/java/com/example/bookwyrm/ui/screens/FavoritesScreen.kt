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

@Composable
fun FavoritesScreen(
    viewModel: MainViewModel = viewModel()
) {
    val favorites by viewModel.favorites.collectAsState()

    // the favorite whose note is being edited (null = dialog closed)
    var editingFavorite by remember { mutableStateOf<Favorite?>(null) }
    var noteText by remember { mutableStateOf("") }

    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No favorites yet")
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

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp)) {

            if (imageRes != 0) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = favorite.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "#${displayNumber}: ${favorite.title}")
                Text(text = favorite.category)
                Text(text = favorite.address)
                Text(text = "Note: ${favorite.note ?: "(nothing yet)"}")

                Row {
                    TextButton(onClick = onEditNote) {
                        Text(if (favorite.note == null) "Add note" else "Edit note")
                    }
                    TextButton(onClick = onDelete) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

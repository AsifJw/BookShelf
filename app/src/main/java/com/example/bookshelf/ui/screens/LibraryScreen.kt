package com.example.bookshelf.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bookshelf.data.local.BookEntity

@Composable
fun LibraryScreen(
    books: List<BookEntity>,
    onToggleCompleted: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    if (books.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(25.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "The library is empty. Search for a book title and click \"Add to Library\" to save it.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(17.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            items(books, key = { it.id }) { book ->
                LibraryBookCard(
                    book = book,
                    onToggleCompleted = { onToggleCompleted(book.id, it) },
                    onDelete = { onDelete(book.id) }
                )
            }
        }
    }
}

@Composable
private fun LibraryBookCard(
    book: BookEntity,
    onToggleCompleted: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(coverUrl = book.coverUrl, title = book.title)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text(book.authorname, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = book.isCompleted,
                        onCheckedChange = onToggleCompleted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (book.isCompleted) "Completed" else "Reading")
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete ${book.title}")
            }
        }
    }
}
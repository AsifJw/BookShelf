package com.example.bookshelf.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun BookCover(
    coverUrl: String?,
    title: String,
    modifier: Modifier = Modifier
) {
    val errorPainter = rememberVectorPainter(Icons.Default.Warning)

    AsyncImage(
        model = coverUrl,
        contentDescription = "$title cover art",
        placeholder = ColorPainter(Color.LightGray),
        error = errorPainter,
        fallback = errorPainter,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(width = 65.dp, height = 98.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.LightGray)
    )
}
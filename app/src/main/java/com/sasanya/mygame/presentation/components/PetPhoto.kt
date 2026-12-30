package com.sasanya.mygame.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage

@Composable
fun PetPhoto(
    photoPath: String?,
    petName: String,
    modifier: Modifier = Modifier,
) {
    if (photoPath.isNullOrBlank() || photoPath.startsWith("demo://")) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = petName.take(1).ifBlank { "?" },
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        AsyncImage(
            model = photoPath,
            contentDescription = petName,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    }
}

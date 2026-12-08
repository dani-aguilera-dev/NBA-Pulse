package com.nbapulse.app.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nbapulse.app.R
import retrofit2.HttpException
import java.io.IOException

// Convierto el fallo técnico en un texto para el usuario.
// Un 404 aquí significa "no hay stats", no que algo se haya roto.
@StringRes
fun Throwable.toMessageRes(): Int = when {
    this is IOException -> R.string.error_network
    this is HttpException && code() == 404 -> R.string.no_stats
    this is HttpException -> R.string.error_server
    else -> R.string.error_unknown
}

// Si no hay foto (o no carga), al menos se ven las iniciales.
@Composable
fun PlayerAvatar(
    url: String?,
    initials: String,
    size: Int = 44,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            Text(text = initials, style = MaterialTheme.typography.labelLarge)
        } else {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Pantalla de carga con un texto, para no dejar un hueco en blanco.
@Composable
fun LoadingScreen(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(text = message, modifier = Modifier.padding(top = 12.dp))
    }
}

// Cuando no hay nada que enseñar, mejor un mensaje y un botón que una pantalla rota.
@Composable
fun ErrorScreen(
    message: String,
    retry: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text(retry)
        }
    }
}

// Para listas vacías: un texto centrado y ya.
@Composable
fun EmptyMessage(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

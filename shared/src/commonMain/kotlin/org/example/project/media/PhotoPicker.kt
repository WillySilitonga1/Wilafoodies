package org.example.project.media

import androidx.compose.runtime.Composable

@Composable
expect fun rememberPembukaGaleriFoto(onResult: (String) -> Unit): () -> Unit
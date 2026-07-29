package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun QrisBarcode(qrisString: String, modifier: Modifier) {
    // Karena iOS tidak bisa pakai ZXing bawaan Android, tampilkan kotak kosong saja
    Box(modifier = modifier.background(Color.LightGray))
}
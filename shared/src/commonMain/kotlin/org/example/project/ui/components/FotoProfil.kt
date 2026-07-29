package org.example.project.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun FotoProfil(
    fotoUri: String?,
    inisial: String,
    warnaLatar: Color,
    ukuran: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .background(warnaLatar, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // 1. SELALU tampilkan huruf inisial di lapisan paling dasar
        Text(
            text = inisial,
            color = Color.White,
            fontSize = (ukuran.value * 0.4).sp,
            fontWeight = FontWeight.ExtraBold
        )

        // 2. Timpa dengan gambar foto di lapisan atasnya jika URI tersedia
        if (!fotoUri.isNullOrBlank()) {
            AsyncImage(
                model = fotoUri,
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
            )
        }
    }
}
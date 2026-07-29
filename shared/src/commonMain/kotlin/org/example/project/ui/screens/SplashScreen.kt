package org.example.project.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onPindahKePilihAkun: () -> Unit
) {
    // State untuk mengontrol berjalannya progress bar
    var progress by remember { mutableStateOf(0f) }

    // ── PERBAIKAN 1: Durasi tween dipercepat menjadi 600ms per pergerakan ──
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600)
    )

    // Simulasi proses loading / sinkronisasi data
    LaunchedEffect(Unit) {
        progress = 0.3f
        delay(800) // (600ms untuk jalan + 200ms seolah sedang memproses data)

        progress = 0.7f
        delay(900)

        progress = 1.0f
        // ── PERBAIKAN 2: Pastikan delay terakhir lebih lama dari animasi (600ms) ──
        delay(800) // Bar dibiarkan mentok di 100% sejenak selama 200ms sebelum pindah

        // Setelah loading benar-benar 100% selesai, pindah ke layar Pilih Akun
        onPindahKePilihAkun()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEA580C))
    ) {
        // ── AKSEN LINGKARAN BACKGROUND ──
        Box(modifier = Modifier.align(Alignment.TopStart).offset(x = (-60).dp, y = (-40).dp).size(200.dp).background(Color(0xFFF97316).copy(alpha = 0.2f), CircleShape))
        Box(modifier = Modifier.align(Alignment.TopEnd).offset(x = 80.dp, y = 60.dp).size(280.dp).background(Color(0xFFF97316).copy(alpha = 0.2f), CircleShape))
        Box(modifier = Modifier.align(Alignment.BottomStart).offset(x = (-30).dp, y = 120.dp).size(220.dp).background(Color(0xFFF97316).copy(alpha = 0.2f), CircleShape))

        // ── BAGIAN TENGAH (LOGO & NAMA APLIKASI) ──
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(22.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🧑‍🍳", fontSize = 42.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "WILAFOODIES",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sales Tracker & Kasir",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // ── BAGIAN BAWAH (PROGRESS BAR & VERSI) ──
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .fillMaxWidth(0.65f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Menyinkronkan data...",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "WILAFOODIES APPS v1.0",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.example.project.model.Akun
import org.example.project.model.Role
import org.example.project.model.inisialNama

@Composable
fun PinScreen(
    akun: Akun,
    dukungBiometrik: Boolean = false,
    autoTriggerBiometrik: Boolean = false,
    onKembali: () -> Unit,
    onBiometrik: () -> Unit = {},
    onSukses: () -> Unit
) {
    var pinInput by remember(akun.id) { mutableStateOf("") }
    var pinError by remember(akun.id) { mutableStateOf(false) }

    // ── TRIGGER OTOMATIS SAAT LAYAR DIBUKA ──
    LaunchedEffect(Unit) {
        if (dukungBiometrik && autoTriggerBiometrik) {
            onBiometrik()
        }
    }

    LaunchedEffect(pinInput) {
        if (pinInput.length == 4) {
            if (pinInput == akun.pin) {
                onSukses()
            } else {
                pinError = true
                delay(700)
                pinError = false
                pinInput = ""
            }
        }
    }

    fun tekanTombol(key: String) {
        if (pinError) return
        when (key) {
            "del" -> pinInput = pinInput.dropLast(1)
            else -> if (pinInput.length < 4) pinInput += key
        }
    }

    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFFEA580C), Color(0xFF9A3412), Color(0xFF1C1917)),
        start = Offset(0f, 0f),
        end = Offset(900f, 1600f)
    )

    Box(modifier = Modifier.fillMaxSize().background(gradient)) {
        Text(
            "← Kembali",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp,
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 24.dp, start = 20.dp)
                .clickable { onKembali() }
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Avatar
            org.example.project.ui.components.FotoProfil(
                fotoUri = akun.foto,
                inisial = inisialNama(akun.nama),
                warnaLatar = Color(akun.warna),
                ukuran = 80.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(akun.nama, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                if (akun.role == Role.OWNER) "Pemilik" else "Kasir",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text("Masukkan PIN 4 digit", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(20.dp))

            // Dots
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                if (i < pinInput.length) Color.White else Color.White.copy(alpha = 0.25f),
                                CircleShape
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.height(20.dp)) {
                if (pinError) {
                    Text("PIN salah, coba lagi", color = Color(0xFFFCA5A5), fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Numpad
            val pad = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "fp", "0", "del")
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                pad.chunked(3).forEach { baris ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        baris.forEach { key ->
                            val isBlankFp = key == "fp" && !dukungBiometrik
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(
                                        color = if (isBlankFp) Color.Transparent else Color.White.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .then(
                                        if (isBlankFp) Modifier
                                        else
                                            Modifier.clickable {
                                                when (key) {
                                                    "fp" -> onBiometrik()
                                                    else -> tekanTombol(key)
                                                }
                                            }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (key) {
                                    "del" -> Text("⌫", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    "fp" -> {
                                        if (dukungBiometrik) Text("🔓", fontSize = 24.sp)
                                    }
                                    else -> Text(key, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
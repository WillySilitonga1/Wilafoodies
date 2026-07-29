package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Akun
import org.example.project.model.Role
import org.example.project.model.SesiAktif
import org.example.project.model.inisialNama

@Composable
fun LoginScreen(
    daftarAkun: List<Akun>,
    sesiAktifHariIni: List<SesiAktif>,
    onPilihAkun: (Akun) -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFFEA580C), Color(0xFF9A3412), Color(0xFF1C1917)),
        start = Offset(0f, 0f),
        end = Offset(900f, 1600f)
    )

    Box(modifier = Modifier.fillMaxSize().background(gradient)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 48.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("👨‍🍳", fontSize = 36.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("WILAFOODIES", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Sales Tracker & Kasir", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)

            Spacer(modifier = Modifier.weight(1f))

            // Account list
            Text(
                "PILIH AKUN",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                daftarAkun.forEach { akun ->
                    val aktifHariIni = sesiAktifHariIni.any { it.accountId == akun.id }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .clickable { onPilihAkun(akun) }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        org.example.project.ui.components.FotoProfil(
                            fotoUri = akun.foto,
                            inisial = inisialNama(akun.nama),
                            warnaLatar = Color(akun.warna),
                            ukuran = 48.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(akun.nama, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                if (aktifHariIni) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF4ADE80), CircleShape))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("aktif hari ini", color = Color(0xFF86EFAC), fontSize = 11.sp)
                                }
                            }
                            Text(
                                if (akun.role == Role.OWNER) "Pemilik" else "Kasir",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier.size(32.dp).background(Color.White.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔒", fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("WILAFOODIES APPS v1.0", color = Color.White.copy(alpha = 0.25f), fontSize = 11.sp)
        }
    }
}
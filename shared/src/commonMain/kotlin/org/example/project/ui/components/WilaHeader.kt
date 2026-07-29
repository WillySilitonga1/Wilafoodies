package org.example.project.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Akun
import org.example.project.model.SesiAktif
import org.example.project.model.formatRupiah
import org.example.project.model.inisialNama

@Composable
fun WilaHeader(
    title: String,
    namaToko: String,
    tanggalHariIni: String,
    totalPendapatan: Int,
    totalTransaksi: Int,
    targetHarian: Int,
    akunAktif: Akun,
    sesiAktifHariIni: List<SesiAktif>,
    daftarAkun: List<Akun>
) {
    val wilaOrange = Color(0xFFEA580C)
    val targetPct = if (targetHarian > 0) (totalPendapatan.toFloat() / targetHarian).coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(wilaOrange)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👨‍🍳", fontSize = 10.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        namaToko,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(tanggalHariIni, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text("Pendapatan hari ini", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                    Text(formatRupiah(totalPendapatan), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Text("$totalTransaksi transaksi", color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
                }
            }
        }

        if (targetHarian > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Target ${formatRupiah(targetHarian)}", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                Text("${(targetPct * 100).toInt()}%", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = targetPct)
                        .fillMaxHeight()
                        .background(
                            if (targetPct >= 1f) Color(0xFF4ADE80) else Color.White,
                            RoundedCornerShape(3.dp)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row {
                sesiAktifHariIni.take(4).forEach { sesi ->
                    val akunSesi = daftarAkun.find { it.id == sesi.accountId }
                    org.example.project.ui.components.FotoProfil(
                        fotoUri = akunSesi?.foto,
                        inisial = inisialNama(sesi.nama),
                        warnaLatar = Color(sesi.warna),
                        ukuran = 24.dp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            if (sesiAktifHariIni.isNotEmpty()) {
                Box(modifier = Modifier.size(6.dp).background(Color(0xFF4ADE80), CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${sesiAktifHariIni.size} akun aktif hari ini", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
            } else {
                Text("Belum ada sesi hari ini", color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            // -- Ganti inisial Pojok Kanan Atas dengan FotoProfil --
            org.example.project.ui.components.FotoProfil(
                fotoUri = akunAktif.foto,
                inisial = inisialNama(akunAktif.nama),
                warnaLatar = Color(akunAktif.warna),
                ukuran = 22.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(akunAktif.nama, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
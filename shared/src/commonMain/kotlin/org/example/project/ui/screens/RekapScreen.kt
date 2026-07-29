package org.example.project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Transaksi
import org.example.project.model.formatRupiah
import org.example.project.util.tanggalHariIni // ◄ Pastikan import tanggal hari ini ada

@Composable
fun RekapScreen(daftarTransaksi: List<Transaksi>) {
    val wilaOrange = Color(0xFFE65100)

    // ── CEK APAKAH HARI INI HARI MINGGU ──
    val hariIniStr = tanggalHariIni()
    val isHariMinggu = hariIniStr.startsWith("Minggu", ignoreCase = true)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── BANNER PENGINGAT HARI MINGGU DI DALAM APLIKASI ──
        if (isHariMinggu) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔔", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengingat Laporan Mingguan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF92400E)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Jangan lupa Export data penjualan minggu ini sebelum berganti hari ke Senin!",
                                fontSize = 12.sp,
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                }
            }
        }

        if (daftarTransaksi.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada transaksi hari ini.", textAlign = TextAlign.Center, color = Color.Gray)
                }
            }
            return@LazyColumn
        }

        val totalPendapatan = daftarTransaksi.sumOf { it.totalHarga }
        val totalTransaksi = daftarTransaksi.size
        val rataRata = if (totalTransaksi > 0) totalPendapatan / totalTransaksi else 0

        fun ikonMetode(metode: String): String = when {
            metode.contains("Cash", ignoreCase = true) -> "💵"
            metode.contains("QRIS", ignoreCase = true) -> "📱"
            metode.contains("Transfer", ignoreCase = true) -> "🏦"
            else -> "💳"
        }

        val rekapMetode = daftarTransaksi
            .groupBy { it.metode }
            .map { (metode, list) -> Triple(metode, list.sumOf { it.totalHarga }, list.size) }
            .sortedByDescending { it.second }

        item {
            // Kartu Pendapatan Utama
            Card(
                colors = CardDefaults.cardColors(containerColor = wilaOrange),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Pendapatan Hari Ini", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        formatRupiah(totalPendapatan),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        item {
            // Dua kartu statistik kecil
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📊 Transaksi", color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$totalTransaksi", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color.Black)
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📈 Rata-rata", color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatRupiah(rataRata), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.Black)
                    }
                }
            }
        }

        item {
            Text("Berdasarkan Metode Pembayaran", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
        }

        items(rekapMetode) { (metode, total, jumlah) ->
            val persentase = if (totalPendapatan > 0) (total * 100 / totalPendapatan) else 0
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ikonMetode(metode), fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(metode, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("$jumlah transaksi", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                        Text(formatRupiah(total), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = wilaOrange)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(Color(0xFFF5F6F8), RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (persentase / 100f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(wilaOrange, RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
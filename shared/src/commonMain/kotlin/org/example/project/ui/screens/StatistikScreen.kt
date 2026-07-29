package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Transaksi
import org.example.project.model.formatRupiah

@Composable
fun StatistikScreen(daftarTransaksi: List<Transaksi>) {
    var mode by remember { mutableStateOf("Mingguan") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Mingguan", "Semua Data").forEach { tab ->
                val isSelected = mode == tab
                Box(
                    modifier = Modifier.weight(1f)
                        .background(if (isSelected) Color(0xFFEA580C) else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { mode = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tab, color = if (isSelected) Color.White else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Tren Pendapatan", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                // ── TEKS KETERANGAN DIUBAH ──
                Text("Berdasarkan riwayat (Senin - Minggu)", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(30.dp))

                // ── HARI MINGGU DITAMBAHKAN KE DALAM LIST ──
                val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

                // Kelompokkan berdasarkan nama hari
                val groupedByDay = daftarTransaksi.filter { tx ->
                    val namaHari = tx.tanggal.split(",").firstOrNull()?.trim() ?: ""
                    namaHari in urutanHari
                }.groupBy { it.tanggal.split(",").firstOrNull()?.trim() ?: "" }

                // Pasangkan data dengan urutan kaku
                val dataDitampilkan = urutanHari.map { hari ->
                    val total = groupedByDay[hari]?.sumOf { it.totalHarga } ?: 0
                    hari to total
                }

                val maxPendapatan = dataDitampilkan.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1

                Row(
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dataDitampilkan.forEach { (hari, total) ->
                        // Hitung persentase tinggi bar (0.0 sampai 1.0)
                        val percentage = if (maxPendapatan > 0) total.toFloat() / maxPendapatan.toFloat() else 0f

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            // Angka di atas Bar
                            if (total > 0) {
                                Text(formatRupiah(total).replace("Rp ", ""), fontSize = 8.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
                            } else {
                                Text("-", fontSize = 8.sp, color = Color.LightGray, modifier = Modifier.padding(bottom = 6.dp))
                            }

                            // Area Bar Grafik yang Fleksibel
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                // Bar Oranye (Lebar diubah jadi 30.dp agar 7 hari muat semua)
                                Box(
                                    modifier = Modifier
                                        .width(30.dp)
                                        .fillMaxHeight(percentage.coerceAtLeast(0.02f))
                                        .background(
                                            if (total > 0) Color(0xFFEA580C).copy(alpha = 0.85f) else Color(0xFFF3F4F6),
                                            RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Label Bawah (Sen, Sel, Rab, dll)
                            Text(hari.take(3), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}
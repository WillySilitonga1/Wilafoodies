package org.example.project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.example.project.model.Produk
import org.example.project.model.formatRupiah

// ==========================================
// ⚙️ PENGATURAN TOKO & REKENING (GAMPANG DIEDIT)
// ==========================================
object PengaturanToko {
    const val BANK_NAMA = "SeaBank"
    const val BANK_NOMOR = "9011 3441 8032"
    const val BANK_ATAS_NAMA = "Willy Gunawan Silitonga"

    const val EWALLET_NAMA = "DANA / ShopeePay"
    const val EWALLET_NOMOR = "0858-1157-8790"
    const val EWALLET_ATAS_NAMA = "Willy Gunawan Silitonga"

    const val QRIS_NAMA_TOKO = "WilafFood • Kota Cimahi"
    const val QRIS_DATA_ASLI = "00020101021126570011ID.DANA.WWW011893600915325003695702092500369570303UMI51440014ID.CO.QRIS.WWW0215ID10254432668670303UMI5204581353033605802ID5909WilafFood6011Kota Cimahi6105405336304C95E"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatScreen(
    daftarProduk: List<Produk>,
    onTransaksiSukses: (total: Int, metode: String, ringkasan: String) -> Unit
) {
    val keranjang = remember { mutableStateMapOf<Long, Int>() }

    var showPaymentSheet by remember { mutableStateOf(false) }
    var activeDetailScreen by remember { mutableStateOf<String?>(null) }
    var showProcessingScreen by remember { mutableStateOf(false) }
    var showSuccessScreen by remember { mutableStateOf(false) }

    var metodeTerpilih by remember { mutableStateOf("Cash / Tunai") }

    val totalItem = keranjang.values.sum()
    val totalHarga = daftarProduk.sumOf { produk ->
        (keranjang[produk.id] ?: 0) * produk.harga
    }

    val ringkasanItem = daftarProduk
        .filter { (keranjang[it.id] ?: 0) > 0 }
        .joinToString(", ") { "${keranjang[it.id]}x ${it.nama}" }

    // ==========================================
    // 1. HALAMAN UTAMA (KERANJANG KASIR)
    // ==========================================
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
        if (daftarProduk.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Belum ada produk.\nSilakan tambah di tab Produk.", textAlign = TextAlign.Center, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = daftarProduk, key = { it.id }) { produk ->
                    val jumlah = keranjang[produk.id] ?: 0
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(48.dp).background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(produk.emoji, fontSize = 24.sp) }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(produk.nama, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${formatRupiah(produk.harga)}/pcs", color = Color.Gray, fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (jumlah > 0) keranjang[produk.id] = jumlah - 1 }, modifier = Modifier.size(32.dp).background(Color(0xFFF5F6F8), RoundedCornerShape(8.dp))) { Text("➖", fontSize = 12.sp) }
                                Text(text = jumlah.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center)
                                IconButton(onClick = { keranjang[produk.id] = jumlah + 1 }, modifier = Modifier.size(32.dp).background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))) { Text("➕", fontSize = 12.sp) }
                            }
                        }
                    }
                }
            }
        }

        if (totalItem > 0) {
            Surface(color = Color.White, shadowElevation = 16.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Total ($totalItem item)", color = Color.Gray, fontSize = 14.sp)
                        Text(formatRupiah(totalHarga), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFFE65100))
                    }
                    Button(
                        onClick = { showPaymentSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) { Text("🛒 Bayar Sekarang", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }

    // ==========================================
    // 2. BOTTOM SHEET (PILIH METODE PEMBAYARAN)
    // ==========================================
    if (showPaymentSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("TOTAL PEMBAYARAN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(formatRupiah(totalHarga), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                    }
                    IconButton(onClick = { showPaymentSheet = false }, modifier = Modifier.size(36.dp).background(Color(0xFFF1F5F9), CircleShape)) {
                        Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text("Pilih Metode Pembayaran", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                Spacer(modifier = Modifier.height(12.dp))

                val daftarMetode = listOf(
                    Triple("Cash / Tunai", "💵", "Bayar langsung di kasir"),
                    Triple("QRIS", "📱", "Scan QR code untuk bayar"),
                    Triple("Transfer Bank", "🏦", "${PengaturanToko.BANK_NAMA} • ${PengaturanToko.BANK_NOMOR}"),
                    Triple("DANA / ShopeePay", "💳", "Dompet digital & e-wallet")
                )

                daftarMetode.forEach { (namaMetode, ikon, deskripsi) ->
                    val isSelected = metodeTerpilih == namaMetode
                    val borderColor = if (isSelected) Color(0xFF10B981) else Color(0xFFE2E8F0)
                    val bgColor = if (isSelected) Color(0xFFF0FDF4) else Color(0xFFFAFAFA)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = bgColor),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth().padding(vertical = 6.dp)
                            .border(width = if (isSelected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
                            .clickable { metodeTerpilih = namaMetode }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(44.dp).background(Color.White, RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Text(ikon, fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(namaMetode, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                                Text(deskripsi, fontSize = 12.sp, color = Color.Gray)
                            }
                            Box(modifier = Modifier.size(22.dp).border(2.dp, if (isSelected) Color(0xFF10B981) else Color(0xFFCBD5E1), CircleShape), contentAlignment = Alignment.Center) {
                                if (isSelected) Box(modifier = Modifier.size(12.dp).background(Color(0xFF10B981), CircleShape))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { showPaymentSheet = false },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Batal", fontWeight = FontWeight.Bold, color = Color.Gray) }

                    Button(
                        onClick = {
                            showPaymentSheet = false
                            if (metodeTerpilih == "Cash / Tunai") {
                                showProcessingScreen = true
                            } else {
                                activeDetailScreen = metodeTerpilih
                            }
                        },
                        modifier = Modifier.weight(2f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) { Text("Lanjut ${metodeTerpilih.split(" ")[0]}", fontWeight = FontWeight.Bold, color = Color.White) }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // ==========================================
    // 3. HALAMAN DETAIL (ORANYE)
    // ==========================================
    if (activeDetailScreen != null) {
        Dialog(
            onDismissRequest = { activeDetailScreen = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
        ) {
            DetailPembayaranScreen(
                metode = activeDetailScreen!!,
                totalHarga = totalHarga,
                onBatal = { activeDetailScreen = null },
                onLanjut = {
                    activeDetailScreen = null
                    showProcessingScreen = true
                }
            )
        }
    }

    // ==========================================
    // 4. LAYAR MEMPROSES PEMBAYARAN (LOADING KASIR)
    // ==========================================
    if (showProcessingScreen) {
        val iconMetode = when (metodeTerpilih) { "QRIS" -> "📱"; "Transfer Bank" -> "🏦"; else -> "💳" }
        Dialog(
            onDismissRequest = { /* Cegah tutup dengan tap luar */ },
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).background(Color(0xFFF5F3FF), CircleShape).border(2.dp, Color(0xFFEDE9FE), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text(iconMetode, fontSize = 36.sp) }

                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Memproses Pembayaran", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Menunggu konfirmasi penerimaan dana...", fontSize = 15.sp, color = Color.Gray, textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(48.dp))
                    CircularProgressIndicator(color = Color(0xFF6366F1), modifier = Modifier.size(48.dp), strokeWidth = 4.dp)

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            showProcessingScreen = false
                            onTransaksiSukses(totalHarga, metodeTerpilih, ringkasanItem)
                            showSuccessScreen = true
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Konfirmasi Pembayaran Diterima", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { showProcessingScreen = false }) {
                        Text("Batal / Kembali", color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // ==========================================
    // 5. LAYAR PEMBAYARAN BERHASIL (STRUK)
    // ==========================================
    if (showSuccessScreen) {
        Dialog(
            onDismissRequest = { /* Cegah tutup dengan tap luar */ },
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
        ) {
            Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(0.45f).background(Color(0xFF16A34A)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).background(Color.White.copy(alpha = 0.2f), CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("✓", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold) }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Pembayaran Berhasil!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Via $metodeTerpilih", fontSize = 15.sp, color = Color.White.copy(alpha = 0.9f))
                }

                Column(
                    modifier = Modifier.fillMaxWidth().weight(0.55f).background(Color.White).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("JUMLAH DIBAYAR", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF94A3B8), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(formatRupiah(totalHarga), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))

                    Spacer(modifier = Modifier.height(28.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Pesanan", color = Color(0xFF64748B), fontSize = 14.sp)
                                Text("#1042", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Metode bayar", color = Color(0xFF64748B), fontSize = 14.sp)
                                Text(metodeTerpilih, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { showSuccessScreen = false; keranjang.clear() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
                    ) { Text("+ Transaksi Baru", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) }
                }
            }
        }
    }
}

// ==========================================
// KUMPONEN UI KHUSUS DETAIL PEMBAYARAN
// ==========================================
@Composable
fun DetailPembayaranScreen(
    metode: String,
    totalHarga: Int,
    onBatal: () -> Unit,
    onLanjut: () -> Unit
) {
    val isQris = metode == "QRIS"
    val isTransfer = metode == "Transfer Bank"

    val headerTitle = metode
    val headerSubtitle = if (isQris) "Scan Barcode" else if (isTransfer) "Transfer Bank" else "Transfer e-Wallet"
    val headerIcon = if (isQris) "📱" else if (isTransfer) "🏦" else "💳"

    val instruksiTop = if (isQris) "Minta pelanggan scan QRIS Toko berikut:"
    else if (isTransfer) "Minta pelanggan transfer ke rekening berikut:"
    else "Minta pelanggan kirim saldo e-Wallet ke nomor berikut:"

    // Menarik data dinamis dari PengaturanToko di atas
    val labelNomor = if (isQris) "QRIS NASIONAL (UMM/DANA)" else if (isTransfer) "NOMOR REKENING (${PengaturanToko.BANK_NAMA})" else "NOMOR TUJUAN (${PengaturanToko.EWALLET_NAMA})"
    val nomorUtama = if (isQris) "" else if (isTransfer) PengaturanToko.BANK_NOMOR else PengaturanToko.EWALLET_NOMOR
    val namaPemilik = if (isQris) PengaturanToko.QRIS_NAMA_TOKO else if (isTransfer) "A.N ${PengaturanToko.BANK_ATAS_NAMA}" else "A.N ${PengaturanToko.EWALLET_ATAS_NAMA}"

    val langkah1 = if (isQris) "Buka aplikasi M-Banking / E-Wallet pilihan" else if (isTransfer) "Buka aplikasi M-Banking (${PengaturanToko.BANK_NAMA})" else "Buka aplikasi ${PengaturanToko.EWALLET_NAMA}"
    val langkah2 = if (isQris) "Pilih menu QRIS / Scan untuk membayar" else "Pilih Transfer → masukkan nomor di atas"

    // String Data QRIS Asli & Konversi ke Dinamis
    val qrisDinamis = generateQrisDinamis(PengaturanToko.QRIS_DATA_ASLI, totalHarga)

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF97316)).padding(horizontal = 24.dp, vertical = 24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Text(headerIcon, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(headerTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)
                        Text(headerSubtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                Text(instruksiTop, color = Color(0xFF64748B), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Box(modifier = Modifier.fillMaxHeight().width(6.dp).background(Color(0xFFF97316)))

                        if (isQris) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(labelNomor, color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(16.dp))

                                // KOTAK QRIS DIPERBESAR
                                Box(
                                    modifier = Modifier
                                        .size(260.dp)
                                        .background(Color.White, RoundedCornerShape(12.dp))
                                        .border(2.dp, Color(0xFFF97316), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    QrisBarcode(qrisString = qrisDinamis, modifier = Modifier.fillMaxSize())
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(20.dp).background(Color(0xFFF97316), CircleShape), contentAlignment = Alignment.Center) {
                                        Text("W", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) // Inisial "W" pas untuk Willy / WilafFood
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(namaPemilik, color = Color(0xFF64748B), fontSize = 14.sp)
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                                Text(labelNomor, color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(nomorUtama, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Color(0xFF0F172A))
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(20.dp).background(Color(0xFFF97316), CircleShape), contentAlignment = Alignment.Center) {
                                        Text("W", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(namaPemilik, color = Color(0xFF64748B), fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Total Tagihan", color = Color(0xFF64748B), fontSize = 14.sp)
                        Text(formatRupiah(totalHarga), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color(0xFFEA580C))
                    }
                }

                // ── MENGHILANGKAN LANGKAH 1, 2, 3 KHUSUS UNTUK QRIS ──
                if (!isQris) {
                    Spacer(modifier = Modifier.height(24.dp))
                    StepItem(number = 1, text = langkah1)
                    Spacer(modifier = Modifier.height(12.dp))
                    StepItem(number = 2, text = langkah2)
                    Spacer(modifier = Modifier.height(12.dp))
                    StepItem(number = 3, text = "Tunjukkan bukti pembayaran ke kasir")
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("● ● ●", color = Color(0xFFF97316), fontSize = 10.sp, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Menunggu konfirmasi pelanggan", color = Color(0xFF94A3B8), fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onBatal,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) { Text("Batal", fontWeight = FontWeight.Bold, color = Color(0xFF64748B)) }

                    Button(
                        onClick = onLanjut,
                        modifier = Modifier.weight(2.5f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                    ) {
                        // Teks tombol yang dinamis sesuai metode
                        Text(
                            text = if (isQris) "QRIS Selesai" else "Saldo Diterima",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepItem(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.size(24.dp).background(Color(0xFFF97316), CircleShape), contentAlignment = Alignment.Center) {
            Text(number.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = Color(0xFF475569), fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

// ==========================================
// FUNGSI PENGUBAH QRIS STATIS -> DINAMIS
// ==========================================
fun generateQrisDinamis(qrisStatis: String, nominal: Int): String {
    var payload = qrisStatis.replace("010211", "010212")
    payload = payload.dropLast(8)
    val nominalStr = nominal.toString()
    val panjangNominal = nominalStr.length.toString().padStart(2, '0')
    val tagNominal = "54$panjangNominal$nominalStr"
    payload = payload + tagNominal + "6304"

    var crc = 0xFFFF
    val polynomial = 0x1021
    for (char in payload) {
        crc = crc xor (char.code shl 8)

        // ── KITA GUNAKAN REPEAT AGAR TIDAK ERROR & TIDAK WARNING ──
        repeat(8) {
            crc = if ((crc and 0x8000) != 0) {
                (crc shl 1) xor polynomial
            } else {
                crc shl 1
            }
        }
        crc = crc and 0xFFFF
    }

    val crcBaru = crc.toString(16).uppercase().padStart(4, '0')
    return payload + crcBaru
}

// ==========================================
// DEKLARASI EXPECT FUNGSI LINTAS PLATFORM
// ==========================================
@Composable
expect fun QrisBarcode(qrisString: String, modifier: Modifier = Modifier)
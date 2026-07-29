package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.media.rememberPembukaGaleriFoto
import org.example.project.model.Akun
import org.example.project.model.Role
import org.example.project.model.SesiAktif
import org.example.project.model.TokoConfig
import org.example.project.model.formatRupiah
import org.example.project.model.inisialNama
import org.example.project.model.sisaHariGantiFoto
import org.example.project.ui.components.FotoProfil
import org.example.project.util.waktuSekarangMillis

private val orange = Color(0xFFEA580C)
private val muted = Color(0xFFF0F1F3)
private val mutedText = Color(0xFF6B7280)
private val border = Color(0x14000000)

@Composable
private fun SectionCard(judul: String? = null, aksiKanan: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            if (judul != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(judul.uppercase(), color = mutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    aksiKanan?.invoke()
                }
                HorizontalDivider(color = border)
            }
            content()
        }
    }
}

@Composable
private fun Baris(
    ikon: String, ikonBg: Color, judul: String, subjudul: String,
    judulColor: Color = Color.Black, onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(36.dp).background(ikonBg, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(ikon, fontSize = 16.sp) }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(judul, color = judulColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subjudul, color = mutedText, fontSize = 12.sp)
        }
        if (onClick != null) Text("›", color = mutedText, fontSize = 20.sp)
    }
}

@Composable
fun SettingsScreen(
    akunAktif: Akun,
    sesiAktifHariIni: List<SesiAktif>,
    daftarAkun: List<Akun>,
    toko: TokoConfig,
    hasFingerprint: Boolean,
    hasFaceId: Boolean,
    fingerprintAktif: Boolean,
    faceIdAktif: Boolean,
    onToggleFingerprint: (Boolean) -> Unit,
    onToggleFaceId: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onUbahPin: (lama: String, baru: String, konfirmasi: String) -> Boolean,
    onGantiFoto: (String) -> Unit,
    onUpdateToko: (nama: String, target: Int) -> Unit,
    onBackupData: (String) -> Unit,
    onResetHariIni: () -> Unit,
    onHapusSemuaRiwayat: () -> Unit
) {
    var showUbahPin by remember { mutableStateOf(false) }
    var showEditToko by remember { mutableStateOf(false) }
    var showEditRekening by remember { mutableStateOf(false) } // State baru untuk dialog rekening
    var showResetConfirm by remember { mutableStateOf(false) }
    var showHapusConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        var showCooldownInfo by remember { mutableStateOf(false) }
        val sisaHari = sisaHariGantiFoto(akunAktif, waktuSekarangMillis())
        val bukaGaleri = rememberPembukaGaleriFoto { uriFoto -> onGantiFoto(uriFoto) }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        FotoProfil(
                            fotoUri = akunAktif.foto, inisial = inisialNama(akunAktif.nama),
                            warnaLatar = Color(akunAktif.warna), ukuran = 64.dp,
                            modifier = Modifier.clickable {
                                if (sisaHari > 0) showCooldownInfo = true else bukaGaleri()
                            }
                        )
                        Box(
                            modifier = Modifier.align(Alignment.BottomEnd).size(22.dp)
                                .background(if (sisaHari > 0) Color.Gray else orange, CircleShape)
                                .clickable {
                                    if (sisaHari > 0) showCooldownInfo = true else bukaGaleri()
                                },
                            contentAlignment = Alignment.Center
                        ) { Text("📷", fontSize = 10.sp) }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            akunAktif.nama,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = if (akunAktif.role == Role.OWNER) orange else Color(0xFF7C3AED),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                if (akunAktif.role == Role.OWNER) "🔑 Pemilik" else "💼 Kasir",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (sisaHari > 0) "Foto diganti lagi dalam $sisaHari hari" else "Tap foto untuk ganti",
                            fontSize = 10.sp,
                            color = mutedText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = muted,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).clickable { showUbahPin = true }) {
                        Text(
                            "🔒 Ubah PIN",
                            modifier = Modifier.padding(vertical = 11.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    }
                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).clickable { onLogout() }) {
                        Text(
                            "↩ Keluar",
                            modifier = Modifier.padding(vertical = 11.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFDC2626)
                        )
                    }
                }
            }
        }

        if (showCooldownInfo) {
            AlertDialog(
                onDismissRequest = { showCooldownInfo = false },
                title = { Text("Belum Bisa Ganti Foto", fontWeight = FontWeight.Bold) },
                text = { Text("Foto profil cuma bisa diganti 1x setiap 7 hari.") },
                confirmButton = {
                    Button(
                        onClick = { showCooldownInfo = false },
                        colors = ButtonDefaults.buttonColors(containerColor = orange)
                    ) { Text("Oke") }
                }
            )
        }

        SectionCard(judul = "Sesi Aktif Hari Ini") {
            if (sesiAktifHariIni.isEmpty()) {
                Text(
                    "Belum ada akun yang login hari ini",
                    color = mutedText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                sesiAktifHariIni.forEachIndexed { i, sesi ->
                    if (i > 0) HorizontalDivider(color = border)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val akunSesi = daftarAkun.find { it.id == sesi.accountId }
                        FotoProfil(
                            fotoUri = akunSesi?.foto,
                            inisial = inisialNama(sesi.nama),
                            warnaLatar = Color(sesi.warna),
                            ukuran = 36.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                sesi.nama + if (sesi.accountId == akunAktif.id) "  (kamu)" else "",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Text(
                                "Login ${sesi.loginAt} · ${if (sesi.role == Role.OWNER) "Pemilik" else "Kasir"}",
                                fontSize = 11.sp,
                                color = mutedText
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val isOnline = sesi.accountId == akunAktif.id

                            Box(
                                modifier = Modifier.size(6.dp)
                                    .background(
                                        if (isOnline) Color(0xFF4ADE80) else Color.Gray,
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isOnline) "Online" else "Offline",
                                color = if (isOnline) Color(0xFF16A34A) else Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        SectionCard(judul = "Pengaturan Toko") {
            Baris(
                ikon = "🏪",
                ikonBg = Color(0xFFFFF3E0),
                judul = "Nama & Target Toko",
                subjudul = "${toko.nama} · Target ${formatRupiah(toko.targetHarian)}",
                onClick = { showEditToko = true }
            )
            HorizontalDivider(color = border)

            // ── MENU BARU UNTUK EDIT REKENING ──
            Baris(
                ikon = "💳",
                ikonBg = Color(0xFFE0E7FF),
                judul = "Rekening & Pembayaran",
                subjudul = "Atur tujuan transfer bank & e-Wallet",
                onClick = { showEditRekening = true }
            )
        }

        SectionCard(judul = "Keamanan Login (Biometrik)") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(36.dp)
                        .background(Color(0xFFE0E7FF), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("👆", fontSize = 16.sp) }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Fingerprint",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasFingerprint) Color.Black else Color.Gray
                    )
                    if (!hasFingerprint) Text(
                        "Tidak didukung perangkat",
                        fontSize = 11.sp,
                        color = Color.Red
                    )
                }
                Switch(
                    checked = fingerprintAktif,
                    onCheckedChange = { if (hasFingerprint) onToggleFingerprint(it) },
                    enabled = hasFingerprint,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = orange
                    )
                )
            }
            HorizontalDivider(color = border)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(36.dp)
                        .background(Color(0xFFE0E7FF), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { Text("🙂", fontSize = 16.sp) }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Face ID",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasFaceId) Color.Black else Color.Gray
                    )
                    if (!hasFaceId) Text(
                        "Tidak didukung perangkat",
                        fontSize = 11.sp,
                        color = Color.Red
                    )
                }
                Switch(
                    checked = faceIdAktif,
                    onCheckedChange = { if (hasFaceId) onToggleFaceId(it) },
                    enabled = hasFaceId,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = orange
                    )
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(36.dp)
                            .background(Color(0xFFDCFCE7), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text("☁️", fontSize = 15.sp) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Sinkronisasi Realtime",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        Text("Terhubung ke Firebase", fontSize = 12.sp, color = mutedText)
                    }
                    Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                        Text(
                            "Aktif",
                            color = Color(0xFF16A34A),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Semua data penjualan, produk, dan akun otomatis tersinkronisasi di seluruh perangkat kasir secara realtime.",
                    fontSize = 12.sp,
                    color = mutedText,
                    lineHeight = 17.sp
                )
            }
        }

        SectionCard(judul = "Manajemen Data") {
            var showBackupDropdown by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                Baris(
                    ikon = "⬇️",
                    ikonBg = Color(0xFFDCFCE7),
                    judul = "Backup Data",
                    subjudul = "Pilih format: JSON, PDF, atau Excel",
                    onClick = { showBackupDropdown = true })
                DropdownMenu(
                    expanded = showBackupDropdown,
                    onDismissRequest = { showBackupDropdown = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    DropdownMenuItem(
                        text = { Text("📄 Export ke JSON") },
                        onClick = { showBackupDropdown = false; onBackupData("JSON") })
                    DropdownMenuItem(
                        text = { Text("📕 Export ke PDF") },
                        onClick = { showBackupDropdown = false; onBackupData("PDF") })
                    DropdownMenuItem(
                        text = { Text("📊 Export ke Excel") },
                        onClick = { showBackupDropdown = false; onBackupData("Excel") })
                }
            }
            HorizontalDivider(color = border)
            Baris(
                "🔄",
                Color(0xFFFEF3C7),
                "Reset Data Hari Ini",
                "Hapus semua transaksi hari ini",
                onClick = { showResetConfirm = true })
            if (akunAktif.role == Role.OWNER) {
                HorizontalDivider(color = border)
                Baris(
                    "⚠️",
                    Color(0xFFFFEBEE),
                    "Hapus Semua Riwayat",
                    "Hapus seluruh data penjualan",
                    judulColor = Color(0xFFDC2626),
                    onClick = { showHapusConfirm = true })
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    // ==========================================
    // ⚙️ DIALOG-DIALOG PENGATURAN
    // ==========================================

    if (showUbahPin) {
        var lama by remember { mutableStateOf("") }
        var baru by remember { mutableStateOf("") }
        var konfirmasi by remember { mutableStateOf("") }
        var error by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showUbahPin = false },
            title = { Text("Ubah PIN", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = lama, onValueChange = { lama = it.take(4).filter(Char::isDigit) },
                        label = { Text("PIN Lama") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = baru, onValueChange = { baru = it.take(4).filter(Char::isDigit) },
                        label = { Text("PIN Baru") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = konfirmasi, onValueChange = { konfirmasi = it.take(4).filter(Char::isDigit) },
                        label = { Text("Konfirmasi PIN Baru") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth()
                    )
                    if (error) Text("PIN lama salah / konfirmasi tidak cocok", color = Color.Red, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { if (onUbahPin(lama, baru, konfirmasi)) showUbahPin = false else error = true },
                    enabled = lama.length == 4 && baru.length == 4 && konfirmasi.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = orange)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showUbahPin = false }) { Text("Batal") } })
    }

    if (showEditToko) {
        var nama by remember { mutableStateOf(toko.nama) }
        var target by remember { mutableStateOf(toko.targetHarian.toString()) }
        AlertDialog(
            onDismissRequest = { showEditToko = false },
            title = { Text("Pengaturan Toko", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nama, onValueChange = { nama = it },
                        label = { Text("Nama Toko") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = target, onValueChange = { target = it.filter(Char::isDigit) },
                        label = { Text("Target Harian") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateToko(nama.trim(), target.toIntOrNull() ?: 0)
                        showEditToko = false
                    },
                    enabled = nama.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = orange)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showEditToko = false }) { Text("Batal") } }
        )
    }

    // ── DIALOG BARU: EDIT REKENING & EWALLET ──
    if (showEditRekening) {
        var bankNama by remember { mutableStateOf("SeaBank") }
        var bankNomor by remember { mutableStateOf("901234567890") }
        var ewalletNomor by remember { mutableStateOf("0858-1157-8790") }
        var atasNama by remember { mutableStateOf("Willy Gunawan Silitonga") }

        AlertDialog(
            onDismissRequest = { showEditRekening = false },
            title = { Text("Rekening & E-Wallet", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = atasNama, onValueChange = { atasNama = it },
                        label = { Text("Nama Pemilik (a.n)") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bankNama, onValueChange = { bankNama = it },
                        label = { Text("Nama Bank (Cth: SeaBank)") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bankNomor, onValueChange = { bankNomor = it },
                        label = { Text("Nomor Rekening") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ewalletNomor, onValueChange = { ewalletNomor = it },
                        label = { Text("Nomor DANA / ShopeePay") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // TODO: Tambahkan fungsi simpan ke Database/TokoConfig disini
                        showEditRekening = false
                    },
                    enabled = atasNama.isNotBlank() && bankNomor.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = orange)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showEditRekening = false }) { Text("Batal") } }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Data Hari Ini?", fontWeight = FontWeight.Bold) },
            text = { Text("Transaksi hari ini akan dihapus permanen.") },
            confirmButton = {
                Button(
                    onClick = { onResetHariIni(); showResetConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Batal") } }
        )
    }
    if (showHapusConfirm) {
        AlertDialog(
            onDismissRequest = { showHapusConfirm = false },
            title = { Text("Hapus Semua Riwayat?", fontWeight = FontWeight.Bold) },
            text = { Text("Seluruh data akan dihapus permanen.") },
            confirmButton = {
                Button(
                    onClick = { onHapusSemuaRiwayat(); showHapusConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) { Text("Hapus Semua") }
            },
            dismissButton = { TextButton(onClick = { showHapusConfirm = false }) { Text("Batal") } }
        )
    }
}
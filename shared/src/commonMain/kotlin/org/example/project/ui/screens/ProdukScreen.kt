package org.example.project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.example.project.model.Produk
import org.example.project.model.formatRupiah
import kotlin.random.Random

@Composable
fun ProdukScreen(
    daftarProduk: List<Produk>,
    onTambahProduk: (Produk) -> Unit,
    onHapusProduk: (Long) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var inputNama by remember { mutableStateOf("") }
    var inputHarga by remember { mutableIntStateOf(0) }
    var inputEmoji by remember { mutableStateOf("📦") }

    // State untuk memunculkan pop-up grid ikon
    var showIconPicker by remember { mutableStateOf(false) }

    // Daftar ikon makanan dan minuman yang lebih lengkap & menarik
    val pilihanIkon = listOf(
        "📦", "🍔", "🍕", "🌭", "🍗", "🌮", "🌯", "🍜", "🍝", "🍚",
        "🥟", "🍤", "🥐", "🥪", "🥗", "🍳", "🍩", "🍰", "🧁", "🍦",
        "🍧", "☕", "🥤", "🧋", "🍹", "🍵", "🧊", "🍫", "🍿", "🍓"
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${daftarProduk.size} PRODUK", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
            Button(
                onClick = { inputNama = ""; inputHarga = 0; showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                shape = RoundedCornerShape(8.dp)
            ) { Text("➕ Tambah Produk", fontWeight = FontWeight.Bold) }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items = daftarProduk, key = { produk -> produk.id }) { produk ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(56.dp).background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(produk.emoji, fontSize = 28.sp) }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(produk.nama, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("${formatRupiah(produk.harga)}/pcs", color = Color.Gray, fontSize = 14.sp)
                        }
                        IconButton(onClick = { onHapusProduk(produk.id) }, modifier = Modifier.background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp)).size(40.dp)) { Text("🗑️", fontSize = 18.sp) }
                    }
                }
            }
        }
    }

    // ── DIALOG TAMBAH PRODUK UTAMA ──
    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Produk Baru", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)

                    // 1. Tombol Buka Pop-up Ikon
                    Column {
                        Text("Ikon Produk", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedCard(
                            onClick = { showIconPicker = true }, // <--- Buka Pop-up Grid
                            colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, Color(0x33000000))
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(inputEmoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Pilih Ikon...", color = Color.Gray, fontSize = 14.sp)
                                }
                                Text("▶️", fontSize = 12.sp)
                            }
                        }
                    }

                    // 2. Input Nama
                    Column {
                        Text("Nama Produk", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(value = inputNama, onValueChange = { inputNama = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Cth: Matcha Latte") }, shape = RoundedCornerShape(12.dp))
                    }

                    // 3. Input Harga dengan Titik Ribuan Otomatis
                    Column {
                        Text("Harga (Rp)", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (inputHarga >= 1000) inputHarga -= 1000 else inputHarga = 0 }, modifier = Modifier.background(Color(0xFFF5F6F8), RoundedCornerShape(12.dp)).size(48.dp)) { Text("➖") }

                            val textTampil = if (inputHarga == 0) "" else formatRupiah(inputHarga).replace("Rp ", "")

                            OutlinedTextField(
                                value = textTampil,
                                onValueChange = { stringBaru ->
                                    val angkaMurni = stringBaru.filter { it.isDigit() }
                                    inputHarga = angkaMurni.toIntOrNull() ?: 0
                                },
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                                textStyle = TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp)
                            )

                            IconButton(onClick = { inputHarga += 1000 }, modifier = Modifier.background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp)).size(48.dp)) { Text("➕") }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (inputNama.isNotBlank() && inputHarga > 0) {
                                onTambahProduk(Produk(id = Random.nextLong(), emoji = inputEmoji, nama = inputNama, harga = inputHarga))
                                showDialog = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                        shape = RoundedCornerShape(12.dp), enabled = inputNama.isNotBlank() && inputHarga > 0
                    ) { Text("Simpan Produk", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    // ── DIALOG KEDUA: GRID PEMILIH IKON ──
    if (showIconPicker) {
        AlertDialog(
            onDismissRequest = { showIconPicker = false },
            title = { Text("Pilih Ikon Makanan", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                // LazyVerticalGrid membuat daftar ikon otomatis berjajar rapi ke samping & ke bawah
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5), // 5 ikon dalam satu baris
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.heightIn(max = 300.dp) // Membatasi tinggi agar bisa di-scroll jika kepanjangan
                ) {
                    items(pilihanIkon) { ikon ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(if (inputEmoji == ikon) Color(0xFFFFF3E0) else Color(0xFFF5F6F8), RoundedCornerShape(12.dp))
                                .clickable {
                                    inputEmoji = ikon
                                    showIconPicker = false // Tutup pop-up setelah ikon dipilih
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ikon, fontSize = 26.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIconPicker = false }) {
                    Text("Batal", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
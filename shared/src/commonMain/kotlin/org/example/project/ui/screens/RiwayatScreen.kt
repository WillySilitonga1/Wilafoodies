@file:OptIn(ExperimentalMaterial3Api::class)

package org.example.project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.window.Dialog
import org.example.project.model.Transaksi
import org.example.project.model.formatRupiah
import org.example.project.util.formatTanggalMillis
import kotlin.random.Random

@Composable
fun RiwayatScreen(
    daftarTransaksi: List<Transaksi>,
    onHapusBatch: (List<Long>) -> Unit,
    onSimpanTransaksi: (Transaksi) -> Unit
) {
    var modePilih by remember { mutableStateOf(false) }
    val daftarTerpilih = remember { mutableStateListOf<Long>() }

    var transaksiDiedit by remember { mutableStateOf<Transaksi?>(null) }
    var showDialogForm by remember { mutableStateOf(false) }

    fun bukaFormTambahSusulan() {
        transaksiDiedit = null
        showDialogForm = true
    }

    fun bukaFormEdit(transaksi: Transaksi) {
        transaksiDiedit = transaksi
        showDialogForm = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (daftarTransaksi.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada riwayat transaksi.", textAlign = TextAlign.Center, color = Color.Gray)
            }
        } else {
            val groupedMap = daftarTransaksi.reversed().groupBy { it.tanggal }
            var expandedGroups by remember { mutableStateOf(groupedMap.keys.associateWith { false }) }

            Column(modifier = Modifier.fillMaxSize()) {
                // ── HEADER MODE PILIH ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (modePilih) Color(0xFFFFF3E0) else Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (modePilih) {
                        Text("${daftarTerpilih.size} Terpilih", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        TextButton(onClick = { modePilih = false; daftarTerpilih.clear() }) {
                            Text("Batal", color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("Daftar Riwayat", fontWeight = FontWeight.Bold, color = Color.Gray)
                        TextButton(onClick = { modePilih = true }) {
                            Text("Pilih (Hapus)", color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    groupedMap.forEach { (tanggal, transaksiList) ->
                        val totalHariItu = transaksiList.sumOf { it.totalHarga }
                        val isExpanded = expandedGroups[tanggal] ?: false

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedGroups = expandedGroups.toMutableMap().apply { this[tanggal] = !isExpanded } }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (isExpanded) "🔽 " else "▶️ ", fontSize = 14.sp)
                                    Text(tanggal.ifEmpty { "Riwayat Lama" }, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.Black)
                                }
                                Text(formatRupiah(totalHariItu), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFEA580C))
                            }
                            HorizontalDivider(color = Color(0x14000000))
                        }

                        if (isExpanded) {
                            items(transaksiList) { transaksi ->
                                val isSelected = daftarTerpilih.contains(transaksi.id)

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFFFF3E0) else Color.White),
                                    border = if (isSelected) BorderStroke(2.dp, Color(0xFFEA580C)) else null,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp, bottom = 4.dp)
                                        .clickable {
                                            if (modePilih) {
                                                if (isSelected) daftarTerpilih.remove(transaksi.id) else daftarTerpilih.add(transaksi.id)
                                            }
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("ID: #${transaksi.id.toString().takeLast(4)}", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(transaksi.waktu, fontSize = 12.sp, color = Color.Gray)
                                                if (!modePilih) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Box(
                                                        modifier = Modifier.size(28.dp).background(Color(0xFFF5F6F8), CircleShape).clickable { bukaFormEdit(transaksi) },
                                                        contentAlignment = Alignment.Center
                                                    ) { Text("✏️", fontSize = 12.sp) }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(transaksi.daftarItem, fontSize = 14.sp, color = Color.Black)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp)) {
                                                Text(transaksi.metode, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(formatRupiah(transaksi.totalHarga), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFFE65100))
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(8.dp)) }
                        }
                    }
                }
            }
        }

        if (!modePilih) {
            FloatingActionButton(
                onClick = { bukaFormTambahSusulan() },
                containerColor = Color(0xFFEA580C),
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Text("➕", fontSize = 24.sp, color = Color.White) }
        }

        if (modePilih && daftarTerpilih.isNotEmpty()) {
            Button(
                onClick = {
                    onHapusBatch(daftarTerpilih.toList())
                    modePilih = false
                    daftarTerpilih.clear()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("🗑️ Hapus ${daftarTerpilih.size} Transaksi", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
    }

    // ── DIALOG FORM YANG SANGAT AESTHETIC ──
    if (showDialogForm) {
        var inputTanggal by remember { mutableStateOf(transaksiDiedit?.tanggal ?: "") }
        var inputWaktu by remember { mutableStateOf(transaksiDiedit?.waktu ?: "") }
        var inputItem by remember { mutableStateOf(transaksiDiedit?.daftarItem ?: "") }
        var inputHarga by remember { mutableStateOf(transaksiDiedit?.totalHarga ?: 0) }
        var inputMetode by remember { mutableStateOf(transaksiDiedit?.metode ?: "Cash / Tunai") }

        var showDatePicker by remember { mutableStateOf(false) }
        var showTimePicker by remember { mutableStateOf(false) }
        var expandedMetode by remember { mutableStateOf(false) }

        val datePickerState = rememberDatePickerState()
        val timePickerState = rememberTimePickerState(initialHour = 12, initialMinute = 0, is24Hour = true)

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            inputTanggal = formatTanggalMillis(millis)
                        }
                        showDatePicker = false
                    }) { Text("Pilih") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        if (showTimePicker) {
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                title = { Text("Pilih Jam Transaksi", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = { TimePicker(state = timePickerState) },
                confirmButton = {
                    TextButton(onClick = {
                        val h = timePickerState.hour.toString().padStart(2, '0')
                        val m = timePickerState.minute.toString().padStart(2, '0')
                        inputWaktu = "$h:$m"
                        showTimePicker = false
                    }) { Text("Oke") }
                },
                dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Batal") } }
            )
        }

        Dialog(onDismissRequest = { showDialogForm = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (transaksiDiedit != null) "Edit Transaksi" else "Transaksi Susulan",
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black
                    )

                    Column {
                        Text("Tanggal", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedCard(
                            onClick = { showDatePicker = true },
                            colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, Color(0x33000000))
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (inputTanggal.isEmpty()) "Pilih Tanggal..." else inputTanggal, color = if (inputTanggal.isEmpty()) Color.Gray else Color.Black)
                                Text("📅")
                            }
                        }
                    }

                    Column {
                        Text("Jam (Waktu)", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedCard(
                            onClick = { showTimePicker = true },
                            colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, Color(0x33000000))
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (inputWaktu.isEmpty()) "Pilih Jam..." else inputWaktu, color = if (inputWaktu.isEmpty()) Color.Gray else Color.Black)
                                Text("⏰")
                            }
                        }
                    }

                    Column {
                        Text("Daftar Item", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = inputItem,
                            onValueChange = { inputItem = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Cth: 2x Matcha") },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Column {
                        Text("Total Harga (Rp)", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (inputHarga >= 5000) inputHarga -= 5000 else inputHarga = 0 },
                                modifier = Modifier.background(Color(0xFFF5F6F8), RoundedCornerShape(12.dp)).size(48.dp)
                            ) { Text("➖") }

                            OutlinedTextField(
                                value = if (inputHarga == 0) "" else inputHarga.toString(),
                                onValueChange = { inputHarga = it.filter(Char::isDigit).toIntOrNull() ?: 0 },
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp)
                            )

                            IconButton(
                                onClick = { inputHarga += 5000 },
                                modifier = Modifier.background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp)).size(48.dp)
                            ) { Text("➕") }
                        }
                    }

                    Column {
                        Text("Metode Pembayaran", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box {
                            OutlinedCard(
                                onClick = { expandedMetode = true },
                                colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
                                border = BorderStroke(1.dp, Color(0x33000000))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(inputMetode)
                                    Text("🔽", fontSize = 12.sp)
                                }
                            }
                            DropdownMenu(expanded = expandedMetode, onDismissRequest = { expandedMetode = false }) {
                                listOf("Cash / Tunai", "QRIS Statis", "Transfer Bank", "DANA / ShopeePay").forEach { opsi ->
                                    DropdownMenuItem(text = { Text(opsi) }, onClick = { inputMetode = opsi; expandedMetode = false })
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val finalTx = Transaksi(
                                id = transaksiDiedit?.id ?: Random.nextLong(),
                                totalHarga = inputHarga,
                                metode = inputMetode,
                                waktu = inputWaktu,
                                daftarItem = inputItem,
                                tanggal = inputTanggal
                            )
                            onSimpanTransaksi(finalTx)
                            showDialogForm = false
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                        shape = RoundedCornerShape(12.dp),
                        enabled = inputTanggal.isNotBlank() && inputWaktu.isNotBlank() && inputItem.isNotBlank() && inputHarga > 0
                    ) { Text("Simpan Transaksi", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
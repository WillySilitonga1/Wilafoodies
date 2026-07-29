package org.example.project.util

import org.example.project.model.Transaksi

// HAPUS parameter context. Biarkan layer platform yang mengaturnya sendiri.
expect fun exportLaporanDanShare(format: String, daftarTransaksi: List<Transaksi>)
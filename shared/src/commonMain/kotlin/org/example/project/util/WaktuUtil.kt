package org.example.project.util

expect fun waktuSekarangMillis(): Long
expect fun tanggalHariIni(): String
expect fun jamSekarang(): String
expect fun formatTanggalMillis(millis: Long): String // <--- TAMBAHKAN INI
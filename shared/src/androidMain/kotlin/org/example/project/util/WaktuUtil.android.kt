package org.example.project.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun waktuSekarangMillis(): Long = System.currentTimeMillis()

actual fun tanggalHariIni(): String {
    val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
    return sdf.format(Date())
}

actual fun jamSekarang(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID"))
    return sdf.format(Date())
}

// TAMBAHKAN BLOK INI:
actual fun formatTanggalMillis(millis: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
    return sdf.format(Date(millis))
}
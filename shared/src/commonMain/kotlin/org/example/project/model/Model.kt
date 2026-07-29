package org.example.project.model

data class Produk(
    val id: Long,
    val emoji: String,
    val nama: String,
    val harga: Int
)

data class Transaksi(
    val id: Long,
    val totalHarga: Int,
    val metode: String,
    val waktu: String,
    val daftarItem: String,
    val tanggal: String = ""
)

enum class Role { OWNER, KASIR }

data class Akun(
    val id: Long,
    val nama: String,
    val pin: String,
    val role: Role,
    val warna: Long, // format ARGB, misal 0xFFEA580C
    val foto: String? = null, // URI/path foto profil, null = pakai inisial
    val fotoDiubahPadaMillis: Long? = null // waktu terakhir foto diganti, null = belum pernah ganti
)

data class SesiAktif(
    val accountId: Long,
    val nama: String,
    val role: Role,
    val warna: Long,
    val loginAt: String
)

data class TokoConfig(
    val nama: String = "WILAFOODIES",
    val targetHarian: Int = 500_000
)

val WARNA_AKUN = listOf(
    0xFFEA580CL, 0xFF7C3AEDL, 0xFF059669L, 0xFF2563EBL,
    0xFFDB2777L, 0xFF0D9488L, 0xFFD97706L, 0xFFDC2626L
)

val DAFTAR_AKUN_DEFAULT = listOf(
    Akun(id = 1L, nama = "Wiuu", pin = "2607", role = Role.OWNER, warna = WARNA_AKUN[0]),
    Akun(id = 2L, nama = "Borsin", pin = "2607", role = Role.OWNER, warna = WARNA_AKUN[2])
)

fun inisialNama(nama: String): String = nama.trim().take(1).uppercase().ifEmpty { "?" }

// ── Aturan ganti foto profil: cuma boleh 1x, lalu terkunci 7 hari ──
const val COOLDOWN_GANTI_FOTO_MILLIS = 7L * 24 * 60 * 60 * 1000

/** Berapa hari lagi sebelum boleh ganti foto. 0 = boleh ganti sekarang. */
fun sisaHariGantiFoto(akun: Akun, sekarangMillis: Long): Int {
    val diubah = akun.fotoDiubahPadaMillis ?: return 0
    val sisaMillis = COOLDOWN_GANTI_FOTO_MILLIS - (sekarangMillis - diubah)
    if (sisaMillis <= 0) return 0
    val satuHari = 24L * 60 * 60 * 1000
    return ((sisaMillis + satuHari - 1) / satuHari).toInt()
}

// FUNGSI BANTUAN FORMAT RUPIAH DENGAN TITIK
fun formatRupiah(angka: Int): String {
    val reverse = angka.toString().reversed()
    val formatted = StringBuilder()
    for (i in reverse.indices) {
        if (i > 0 && i % 3 == 0) {
            formatted.append('.')
        }
        formatted.append(reverse[i])
    }
    return "Rp ${formatted.reverse()}"
}
package org.example.project.data

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow
import org.example.project.model.Akun
import org.example.project.model.Produk
import org.example.project.model.SesiAktif
import org.example.project.model.TokoConfig
import org.example.project.model.Transaksi

/**
 * Kontrak penyimpanan data. Implementasi asli (actual) pakai Firebase Realtime Database,
 * ada di androidMain. Semua flow bersifat realtime — otomatis update begitu ada
 * perubahan di server (termasuk dari HP lain).
 */
interface DataRepository {
    fun produkFlow(): Flow<List<Produk>>
    suspend fun tambahProduk(produk: Produk)
    suspend fun hapusProduk(id: Long)

    fun transaksiFlow(): Flow<List<Transaksi>>
    suspend fun tambahTransaksi(transaksi: Transaksi)
    suspend fun hapusSemuaTransaksi()
    suspend fun hapusTransaksi(id: Long) // <--- TAMBAHKAN BARIS INI

    fun akunFlow(): Flow<List<Akun>>
    suspend fun simpanAkun(akun: Akun)
    suspend fun seedAkunJikaKosong(default: List<Akun>)

    fun tokoFlow(): Flow<TokoConfig>
    suspend fun simpanToko(toko: TokoConfig)

    fun sesiAktifFlow(): Flow<List<SesiAktif>>
    suspend fun tambahSesiAktif(sesi: SesiAktif)
}

@Composable
expect fun rememberDataRepository(): DataRepository
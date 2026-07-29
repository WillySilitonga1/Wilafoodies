package org.example.project.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import org.example.project.model.Akun
import org.example.project.model.Produk
import org.example.project.model.Role
import org.example.project.model.SesiAktif
import org.example.project.model.TokoConfig
import org.example.project.model.Transaksi
import org.example.project.model.WARNA_AKUN
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Kecilin Task Firebase (yang berbasis callback Java) jadi suspend function Kotlin biasa. */
private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}

class FirebaseDataRepository : DataRepository {

    private val root: DatabaseReference = Firebase.database.reference

    // ── Produk ──
    override fun produkFlow(): Flow<List<Produk>> =
        nodeFlow(root.child("produk")) { snap -> snap.children.mapNotNull { it.toProduk() } }

    override suspend fun tambahProduk(produk: Produk) {
        root.child("produk").child(produk.id.toString()).setValue(produk.toMap()).awaitTask()
    }

    override suspend fun hapusProduk(id: Long) {
        root.child("produk").child(id.toString()).removeValue().awaitTask()
    }

    // ── Transaksi ──
    override fun transaksiFlow(): Flow<List<Transaksi>> =
        nodeFlow(root.child("transaksi")) { snap -> snap.children.mapNotNull { it.toTransaksi() } }

    override suspend fun tambahTransaksi(transaksi: Transaksi) {
        root.child("transaksi").child(transaksi.id.toString()).setValue(transaksi.toMap()).awaitTask()
    }

    override suspend fun hapusSemuaTransaksi() {
        root.child("transaksi").removeValue().awaitTask()
    }

    // TAMBAHKAN BLOK INI:
    override suspend fun hapusTransaksi(id: Long) {
        root.child("transaksi").child(id.toString()).removeValue().awaitTask()
    }

    // ── Akun ──
    override fun akunFlow(): Flow<List<Akun>> =
        nodeFlow(root.child("akun")) { snap -> snap.children.mapNotNull { it.toAkun() } }

    override suspend fun simpanAkun(akun: Akun) {
        root.child("akun").child(akun.id.toString()).setValue(akun.toMap()).awaitTask()
    }

    override suspend fun seedAkunJikaKosong(default: List<Akun>) {
        val snap = root.child("akun").get().awaitTask()
        if (!snap.exists() || !snap.hasChildren()) {
            default.forEach { akun ->
                root.child("akun").child(akun.id.toString()).setValue(akun.toMap()).awaitTask()
            }
        }
    }

    // ── Toko ──
    override fun tokoFlow(): Flow<TokoConfig> = callbackFlow {
        val ref = root.child("toko")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.toTokoConfig() ?: TokoConfig())
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun simpanToko(toko: TokoConfig) {
        root.child("toko").setValue(mapOf("nama" to toko.nama, "targetHarian" to toko.targetHarian)).awaitTask()
    }

    // ── Sesi Aktif Hari Ini ──
    override fun sesiAktifFlow(): Flow<List<SesiAktif>> =
        nodeFlow(root.child("sesiAktifHariIni")) { snap -> snap.children.mapNotNull { it.toSesiAktif() } }

    override suspend fun tambahSesiAktif(sesi: SesiAktif) {
        root.child("sesiAktifHariIni").child(sesi.accountId.toString()).setValue(sesi.toMap()).awaitTask()
    }

    // ── Helper generik: dengerin satu node realtime & convert isinya ──
    private fun <T> nodeFlow(ref: DatabaseReference, convert: (DataSnapshot) -> List<T>): Flow<List<T>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(convert(snapshot))
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}

@Composable
actual fun rememberDataRepository(): DataRepository = remember { FirebaseDataRepository() }

// ══ Konversi model Kotlin <-> Map/DataSnapshot Firebase (manual, tanpa reflection) ══

private fun Produk.toMap() = mapOf("id" to id, "emoji" to emoji, "nama" to nama, "harga" to harga)
private fun DataSnapshot.toProduk(): Produk? {
    val id = child("id").getValue(Long::class.java) ?: key?.toLongOrNull() ?: return null
    val emoji = child("emoji").getValue(String::class.java) ?: return null
    val nama = child("nama").getValue(String::class.java) ?: return null
    val harga = child("harga").getValue(Long::class.java)?.toInt() ?: return null
    return Produk(id = id, emoji = emoji, nama = nama, harga = harga)
}

private fun Transaksi.toMap() = mapOf(
    "id" to id, "totalHarga" to totalHarga, "metode" to metode, "waktu" to waktu, "daftarItem" to daftarItem, "tanggal" to tanggal
)
private fun DataSnapshot.toTransaksi(): Transaksi? {
    val id = child("id").getValue(Long::class.java) ?: key?.toLongOrNull() ?: return null
    val totalHarga = child("totalHarga").getValue(Long::class.java)?.toInt() ?: return null
    val metode = child("metode").getValue(String::class.java) ?: return null
    val waktu = child("waktu").getValue(String::class.java) ?: return null
    val daftarItem = child("daftarItem").getValue(String::class.java) ?: return null
    val tanggal = child("tanggal").getValue(String::class.java) ?: "Riwayat Lama" // <--- Ambil tanggal
    return Transaksi(id = id, totalHarga = totalHarga, metode = metode, waktu = waktu, daftarItem = daftarItem, tanggal = tanggal)
}

private fun Akun.toMap() = mapOf(
    "id" to id, "nama" to nama, "pin" to pin, "role" to role.name, "warna" to warna,
    "foto" to foto, "fotoDiubahPadaMillis" to fotoDiubahPadaMillis
)
private fun DataSnapshot.toAkun(): Akun? {
    val id = child("id").getValue(Long::class.java) ?: key?.toLongOrNull() ?: return null
    val nama = child("nama").getValue(String::class.java) ?: return null
    val pin = child("pin").getValue(String::class.java) ?: return null
    val role = child("role").getValue(String::class.java)
        ?.let { runCatching { Role.valueOf(it) }.getOrNull() } ?: Role.KASIR
    val warna = child("warna").getValue(Long::class.java) ?: WARNA_AKUN[0]
    val foto = child("foto").getValue(String::class.java)
    val fotoDiubahPadaMillis = child("fotoDiubahPadaMillis").getValue(Long::class.java)
    return Akun(id = id, nama = nama, pin = pin, role = role, warna = warna, foto = foto, fotoDiubahPadaMillis = fotoDiubahPadaMillis)
}

private fun SesiAktif.toMap() = mapOf(
    "accountId" to accountId, "nama" to nama, "role" to role.name, "warna" to warna, "loginAt" to loginAt
)
private fun DataSnapshot.toSesiAktif(): SesiAktif? {
    val accountId = child("accountId").getValue(Long::class.java) ?: key?.toLongOrNull() ?: return null
    val nama = child("nama").getValue(String::class.java) ?: return null
    val role = child("role").getValue(String::class.java)
        ?.let { runCatching { Role.valueOf(it) }.getOrNull() } ?: Role.KASIR
    val warna = child("warna").getValue(Long::class.java) ?: WARNA_AKUN[0]
    val loginAt = child("loginAt").getValue(String::class.java) ?: ""
    return SesiAktif(accountId = accountId, nama = nama, role = role, warna = warna, loginAt = loginAt)
}

private fun DataSnapshot.toTokoConfig(): TokoConfig? {
    if (!exists()) return null
    val nama = child("nama").getValue(String::class.java) ?: "WILAFOODIES"
    val target = child("targetHarian").getValue(Long::class.java)?.toInt() ?: 500_000
    return TokoConfig(nama = nama, targetHarian = target)
}
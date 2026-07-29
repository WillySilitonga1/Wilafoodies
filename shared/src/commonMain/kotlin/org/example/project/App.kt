package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import org.example.project.auth.rememberBiometricAuthenticator
import org.example.project.data.rememberDataRepository
import org.example.project.model.Akun
import org.example.project.model.DAFTAR_AKUN_DEFAULT
import org.example.project.model.SesiAktif
import org.example.project.model.TokoConfig
import org.example.project.model.Transaksi
import org.example.project.ui.components.WilaHeader
import org.example.project.ui.screens.CatatScreen
import org.example.project.ui.screens.LoginScreen
import org.example.project.ui.screens.PinScreen
import org.example.project.ui.screens.ProdukScreen
import org.example.project.ui.screens.RekapScreen
import org.example.project.ui.screens.RiwayatScreen
import org.example.project.ui.screens.SettingsScreen
import org.example.project.ui.screens.SplashScreen // ◄ Import Splash Screen
import org.example.project.ui.screens.StatistikScreen
import org.example.project.util.waktuSekarangMillis
import org.example.project.util.tanggalHariIni
import org.example.project.util.jamSekarang
import kotlin.random.Random

// ── TAMBAHKAN 'SPLASH' DI SINI ──
private enum class AppScreen { SPLASH, LOGIN, PIN, MAIN }

@Composable
fun App() {
    MaterialTheme {
        val repo = rememberDataRepository()
        val scope = rememberCoroutineScope()

        val daftarAkun by repo.akunFlow().collectAsState(initial = emptyList())
        val daftarProduk by repo.produkFlow().collectAsState(initial = emptyList())
        val daftarTransaksi by repo.transaksiFlow().collectAsState(initial = emptyList())
        val sesiAktifHariIni by repo.sesiAktifFlow().collectAsState(initial = emptyList())
        val toko by repo.tokoFlow().collectAsState(initial = TokoConfig())

        LaunchedEffect(Unit) {
            repo.seedAkunJikaKosong(DAFTAR_AKUN_DEFAULT)
        }

        // ── JADIKAN SPLASH SEBAGAI LAYAR PERTAMA KALI DIBUKA ──
        var screen by remember { mutableStateOf(AppScreen.SPLASH) }

        var akunUntukPin by remember { mutableStateOf<Akun?>(null) }
        var akunIdAktif by remember { mutableStateOf<Long?>(null) }
        val akunAktif = daftarAkun.find { it.id == akunIdAktif }

        val biometricAuth = rememberBiometricAuthenticator()

        // State Biometrik standar KMP (Tanpa SharedPreferences Android)
        var fingerprintAktif by remember { mutableStateOf(false) }
        var faceIdAktif by remember { mutableStateOf(false) }

        val dukungFingerprint = biometricAuth.supportFingerprint()
        val dukungFaceId = biometricAuth.supportFaceID()

        var selectedTab by remember { mutableStateOf(0) }

        val stringTanggalHariIni = tanggalHariIni()
        val transaksiHariIni = daftarTransaksi.filter { it.tanggal == stringTanggalHariIni }
        val totalPendapatan = transaksiHariIni.sumOf { it.totalHarga }
        val totalJumlahTransaksi = transaksiHariIni.size

        fun loginSukses(akun: Akun) {
            if (sesiAktifHariIni.none { it.accountId == akun.id }) {
                scope.launch {
                    repo.tambahSesiAktif(
                        SesiAktif(accountId = akun.id, nama = akun.nama, role = akun.role, warna = akun.warna, loginAt = "sekarang")
                    )
                }
            }
            akunIdAktif = akun.id
            screen = AppScreen.MAIN
            selectedTab = 0
        }

        fun logout() {
            akunIdAktif = null
            akunUntukPin = null
            screen = AppScreen.LOGIN
            selectedTab = 0
        }

        // =====================================
        // ALUR NAVIGASI (ROUTING)
        // =====================================

        // 1. TAMPILKAN SPLASH SCREEN
        if (screen == AppScreen.SPLASH) {
            SplashScreen(
                onPindahKePilihAkun = { screen = AppScreen.LOGIN }
            )
            return@MaterialTheme
        }

        // 2. TAMPILKAN MENU LOGIN
        if (screen == AppScreen.LOGIN) {
            LoginScreen(
                daftarAkun = daftarAkun,
                sesiAktifHariIni = sesiAktifHariIni,
                onPilihAkun = { akun ->
                    akunUntukPin = akun
                    screen = AppScreen.PIN
                }
            )
            return@MaterialTheme
        }

        // 3. TAMPILKAN MENU PIN
        if (screen == AppScreen.PIN) {
            val akun = akunUntukPin
            if (akun != null) {
                val isBiometrikNyala = (dukungFingerprint && fingerprintAktif) || (dukungFaceId && faceIdAktif)

                PinScreen(
                    akun = akun,
                    dukungBiometrik = isBiometrikNyala,
                    autoTriggerBiometrik = isBiometrikNyala,
                    onKembali = { screen = AppScreen.LOGIN },
                    onBiometrik = {
                        biometricAuth.autentikasi(onSukses = { loginSukses(akun) }, onGagal = { })
                    },
                    onSukses = { loginSukses(akun) }
                )
            }
            return@MaterialTheme
        }

        // 4. TAMPILKAN MENU UTAMA (MAIN APP)
        val akun = akunAktif ?: return@MaterialTheme
        val wilaOrange = Color(0xFFEA580C)

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                WilaHeader(
                    title = when (selectedTab) { 0 -> "Catat Penjualan"; 1 -> "Rekap Hari Ini"; 2 -> "Grafik"; 3 -> "Riwayat"; 4 -> "Kelola Produk"; 5 -> "Pengaturan"; else -> "" },
                    namaToko = toko.nama,
                    tanggalHariIni = stringTanggalHariIni,
                    totalPendapatan = totalPendapatan,
                    totalTransaksi = totalJumlahTransaksi,
                    targetHarian = toko.targetHarian,
                    akunAktif = akun,
                    sesiAktifHariIni = sesiAktifHariIni,
                    daftarAkun = daftarAkun
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(icon = { Text("📝") }, label = { Text("Catat") }, selected = selectedTab == 0, onClick = { selectedTab = 0 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = wilaOrange, selectedTextColor = wilaOrange, indicatorColor = Color(0xFFFFE0B2)))
                    NavigationBarItem(icon = { Text("📈") }, label = { Text("Hari Ini") }, selected = selectedTab == 1, onClick = { selectedTab = 1 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = wilaOrange, selectedTextColor = wilaOrange, indicatorColor = Color(0xFFFFE0B2)))
                    NavigationBarItem(icon = { Text("📊") }, label = { Text("Grafik") }, selected = selectedTab == 2, onClick = { selectedTab = 2 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = wilaOrange, selectedTextColor = wilaOrange, indicatorColor = Color(0xFFFFE0B2)))
                    NavigationBarItem(icon = { Text("⏱️") }, label = { Text("Riwayat") }, selected = selectedTab == 3, onClick = { selectedTab = 3 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = wilaOrange, selectedTextColor = wilaOrange, indicatorColor = Color(0xFFFFE0B2)))
                    NavigationBarItem(icon = { Text("📦") }, label = { Text("Produk") }, selected = selectedTab == 4, onClick = { selectedTab = 4 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = wilaOrange, selectedTextColor = wilaOrange, indicatorColor = Color(0xFFFFE0B2)))
                    NavigationBarItem(icon = { Text("⚙️") }, label = { Text("Akun") }, selected = selectedTab == 5, onClick = { selectedTab = 5 }, colors = NavigationBarItemDefaults.colors(selectedIconColor = wilaOrange, selectedTextColor = wilaOrange, indicatorColor = Color(0xFFFFE0B2)))
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color(0xFFF5F6F8))) {
                when (selectedTab) {
                    0 -> {
                        CatatScreen(daftarProduk = daftarProduk) { total, metode, ringkasan ->
                            scope.launch { repo.tambahTransaksi(Transaksi(id = Random.nextLong(), totalHarga = total, metode = metode, waktu = "${jamSekarang()} (${akun.nama})", daftarItem = ringkasan, tanggal = stringTanggalHariIni)) }
                        }
                    }
                    1 -> RekapScreen(transaksiHariIni)
                    2 -> StatistikScreen(daftarTransaksi)
                    3 -> RiwayatScreen(
                        daftarTransaksi = daftarTransaksi,
                        onHapusBatch = { listId -> scope.launch { listId.forEach { idTerpilih -> repo.hapusTransaksi(idTerpilih) } } },
                        onSimpanTransaksi = { transaksiFinal -> scope.launch { repo.tambahTransaksi(transaksiFinal) } }
                    )
                    4 -> ProdukScreen(
                        daftarProduk = daftarProduk,
                        onTambahProduk = { produk -> scope.launch { repo.tambahProduk(produk) } },
                        onHapusProduk = { id -> scope.launch { repo.hapusProduk(id) } }
                    )
                    5 -> SettingsScreen(
                        akunAktif = akun, sesiAktifHariIni = sesiAktifHariIni, daftarAkun = daftarAkun, toko = toko,
                        hasFingerprint = dukungFingerprint, hasFaceId = dukungFaceId, fingerprintAktif = fingerprintAktif, faceIdAktif = faceIdAktif,

                        onToggleFingerprint = { isChecked -> fingerprintAktif = isChecked },
                        onToggleFaceId = { isChecked -> faceIdAktif = isChecked },

                        onLogout = { logout() },
                        onUbahPin = { lama, baru, konfirmasi -> if (lama != akun.pin || baru != konfirmasi || baru.length != 4) false else { scope.launch { repo.simpanAkun(akun.copy(pin = baru)) }; true } },
                        onGantiFoto = { uriFoto -> scope.launch { repo.simpanAkun(akun.copy(foto = uriFoto, fotoDiubahPadaMillis = waktuSekarangMillis())) } },
                        onUpdateToko = { nama, target -> scope.launch { repo.simpanToko(TokoConfig(nama = nama, targetHarian = target)) } },

                        onBackupData = { format ->
                            // Context dihapus agar tidak error di commonMain
                            org.example.project.util.exportLaporanDanShare(format, daftarTransaksi)
                        },
                        onResetHariIni = { scope.launch { repo.hapusSemuaTransaksi() } },
                        onHapusSemuaRiwayat = { scope.launch { repo.hapusSemuaTransaksi() } }
                    )
                }
            }
        }
    }
}
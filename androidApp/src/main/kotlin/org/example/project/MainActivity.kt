package org.example.project

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity // ◄ Tetap gunakan FragmentActivity agar Biometrik Fingerprint aman!
import org.example.project.util.globalAndroidContext
import java.util.Calendar

class MainActivity : FragmentActivity() { // ◄ Wajib FragmentActivity
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Qualifier "this." sudah dihapus agar tidak muncul peringatan kuning
        globalAndroidContext = applicationContext

        // Meminta izin notifikasi untuk Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // Cek hari Minggu untuk mengirim notifikasi mingguan
        val calendar = Calendar.getInstance()
        if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
            kirimNotifikasiMingguan(this)
        }

        setContent {
            App()
        }
    }

    private fun kirimNotifikasiMingguan(context: Context) {
        val channelId = "wilafoodies_mingguan"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pengingat Mingguan Wilafoodies",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Pengingat untuk export laporan setiap hari Minggu"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🔔 Waktunya Backup Laporan Mingguan!")
            .setContentText("Hari Minggu nih! Yuk export data penjualan minggu ini sekarang.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Hari Minggu nih! Yuk buka aplikasi Wilafoodies dan export data penjualan minggu ini sekarang sebelum berganti hari ke Senin."))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        notificationManager.notify(2026, builder.build())
    }
}
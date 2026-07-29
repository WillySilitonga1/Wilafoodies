package org.example.project.media

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberPembukaGaleriFoto(onResult: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument() // Menggunakan OpenDocument untuk izin permanen
    ) { uri: Uri? ->
        uri?.let {
            try {
                // Mengunci izin akses baca secara permanen agar foto tak lenyap
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            onResult(it.toString())
        }
    }
    return remember { { launcher.launch(arrayOf("image/*")) } }
}
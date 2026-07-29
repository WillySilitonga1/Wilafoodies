package org.example.project.auth

import android.content.pm.PackageManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class AndroidBiometricAuthenticator(private val activity: FragmentActivity?) : BiometricAuthenticator {

    private fun canAuthenticate(): Boolean {
        if (activity == null) return false
        val status = BiometricManager.from(activity).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        return status == BiometricManager.BIOMETRIC_SUCCESS
    }

    override fun supportFingerprint(): Boolean {
        val pm = activity?.packageManager ?: return false
        // Deteksi sensor sidik jari bawaan Android
        return pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT) && canAuthenticate()
    }

    override fun supportFaceID(): Boolean {
        val pm = activity?.packageManager ?: return false
        // Deteksi sensor wajah (Face ID) bawaan Android
        return pm.hasSystemFeature("android.hardware.biometrics.face") && canAuthenticate()
    }

    override fun autentikasi(onSukses: () -> Unit, onGagal: (String) -> Unit) {
        val act = activity ?: run {
            onGagal("Sistem biometrik tidak siap"); return
        }
        val executor = ContextCompat.getMainExecutor(act)
        val prompt = BiometricPrompt(act, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { onSukses() }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { onGagal(errString.toString()) }
            override fun onAuthenticationFailed() { onGagal("Wajah/Sidik Jari tidak dikenali") }
        })

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Login Kasir")
            .setSubtitle("Gunakan Biometrik untuk masuk")
            .setNegativeButtonText("Gunakan PIN")
            .build()
        prompt.authenticate(info)
    }
}

@Composable
actual fun rememberBiometricAuthenticator(): BiometricAuthenticator {
    val activity = LocalContext.current as? FragmentActivity
    return remember { AndroidBiometricAuthenticator(activity) }
}
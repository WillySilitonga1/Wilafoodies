package org.example.project.auth

import androidx.compose.runtime.Composable

interface BiometricAuthenticator {
    fun supportFingerprint(): Boolean
    fun supportFaceID(): Boolean
    fun autentikasi(onSukses: () -> Unit, onGagal: (String) -> Unit)
}

@Composable
expect fun rememberBiometricAuthenticator(): BiometricAuthenticator
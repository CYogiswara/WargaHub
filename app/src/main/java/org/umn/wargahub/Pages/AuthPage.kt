package org.umn.wargahub.Pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.umn.wargahub.data.AuthState
import org.umn.wargahub.ui.theme.PillShape
import org.umn.wargahub.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthPage(
    viewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val form by viewModel.formState.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val focusManager = LocalFocusManager.current

    val isSignedIn = authState is AuthState.SignedIn
    val canSubmit = !form.isLoading &&
            authState == AuthState.SignedOut

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(if (form.isRegistering) "Daftar akun" else "Masuk")
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "WargaHub",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = if (form.isRegistering) {
                    "Buat akun untuk ikut berbagi informasi lingkungan."
                } else {
                    "Masuk untuk melanjutkan kontribusimu."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (form.isRegistering) {
                OutlinedTextField(
                    value = form.displayName,
                    onValueChange = viewModel::updateDisplayName,
                    label = { Text("Nama lengkap") },
                    enabled = canSubmit,
                    singleLine = true,
                    isError = form.displayNameError != null,
                    supportingText = form.displayNameError?.let { message ->
                        { Text(message) }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    )
                )
            }

            OutlinedTextField(
                value = form.email,
                onValueChange = viewModel::updateEmail,
                label = { Text("Email") },
                enabled = canSubmit,
                singleLine = true,
                isError = form.emailError != null,
                supportingText = form.emailError?.let { message ->
                    { Text(message) }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusManager.moveFocus(FocusDirection.Down)
                    }
                )
            )

            OutlinedTextField(
                value = form.password,
                onValueChange = viewModel::updatePassword,
                label = { Text("Password") },
                enabled = canSubmit,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = form.passwordError != null,
                supportingText = form.passwordError?.let { message ->
                    { Text(message) }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (canSubmit) {
                            focusManager.clearFocus()
                            viewModel.submit()
                        }
                    }
                )
            )

            val message = when {
                form.errorMessage != null -> form.errorMessage
                isSignedIn -> "Kamu sudah masuk."
                authState == AuthState.Initializing -> "Memuat sesi akun…"
                authState is AuthState.SessionUnavailable ->
                    "Sesi belum tersedia. Periksa koneksi internet."
                else -> form.errorMessage ?: form.successMessage
            }

            message?.let {
                val isError = form.errorMessage != null

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = if (isError) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (isError) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.submit()
                },
                enabled = canSubmit,
                shape = PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                if (form.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(12.dp))
                }

                Text(
                    when {
                        form.isLoading -> "Memproses…"
                        isSignedIn -> "Sudah masuk"
                        form.isRegistering -> "Daftar"
                        else -> "Masuk"
                    }
                )
            }

            if (isSignedIn) {
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.signOut()
                    },
                    enabled = !form.isLoading,
                    shape = PillShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        if (form.isLoading) "Memproses…"
                        else "Keluar akun"
                    )
                }
            }

            TextButton(
                onClick = {
                    viewModel.setRegistering(!form.isRegistering)
                },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (form.isRegistering) {
                        "Sudah punya akun? Masuk"
                    } else {
                        "Belum punya akun? Daftar"
                    }
                )
            }
        }
    }
}
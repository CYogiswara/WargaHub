package org.umn.wargahub.Pages

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.umn.wargahub.data.AuthState
import org.umn.wargahub.ui.theme.PillShape
import org.umn.wargahub.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAccountPage(
    viewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    val form by viewModel.formState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Kelola akun") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        enabled = !form.isLoading
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Akses akun",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = if (authState is AuthState.SignedIn) {
                    "Kamu sedang masuk ke WargaHub."
                } else {
                    "Sesi akun belum tersedia. Periksa koneksi internet."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Text(
                text = "Laporan yang belum terkirim tetap tersimpan " +
                        "di perangkat dan membutuhkan akun yang sama untuk dikirim.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            form.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            OutlinedButton(
                onClick = viewModel::signOut,
                enabled = authState is AuthState.SignedIn &&
                        !form.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = PillShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    if (form.isLoading) "Memproses…" else "Keluar akun"
                )
            }
        }
    }
}
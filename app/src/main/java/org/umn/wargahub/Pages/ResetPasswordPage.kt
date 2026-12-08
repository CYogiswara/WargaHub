package org.umn.wargahub.Pages

import androidx.activity.compose.BackHandler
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
import org.umn.wargahub.data.PasswordRecoveryState
import org.umn.wargahub.ui.theme.PillShape
import org.umn.wargahub.viewmodels.PasswordRecoveryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetPasswordPage(
    viewModel: PasswordRecoveryViewModel,
    onClose: () -> Unit,
    onRequestNewLink: () -> Unit,
    onDone: () -> Unit
) {
    val recovery by viewModel.recoveryState.collectAsState()
    val form by viewModel.formState.collectAsState()
    val focusManager = LocalFocusManager.current

    BackHandler {
        if (!form.isSaving) onClose()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Reset password") },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        enabled = !form.isSaving
                    ) {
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (val state = recovery) {
                PasswordRecoveryState.Idle -> {
                    Text(
                        "Mulai pemulihan akun",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("Minta tautan pemulihan melalui email akunmu.")

                    OutlinedButton(onClick = onRequestNewLink) {
                        Text("Minta tautan")
                    }
                }

                PasswordRecoveryState.Verifying -> {
                    CircularProgressIndicator()
                    Text("Memverifikasi tautan pemulihan…")
                }

                is PasswordRecoveryState.Failed -> {
                    Text(
                        "Tautan belum dapat digunakan",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onRequestNewLink,
                        shape = PillShape
                    ) {
                        Text("Minta tautan baru")
                    }
                }

                is PasswordRecoveryState.Ready -> {
                    Text(
                        "Buat password baru",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        "Gunakan password baru yang kuat untuk akunmu.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = form.password,
                        onValueChange = viewModel::updatePassword,
                        label = { Text("Password baru") },
                        enabled = !form.isSaving,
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
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Down)
                            }
                        )
                    )

                    OutlinedTextField(
                        value = form.confirmPassword,
                        onValueChange = viewModel::updateConfirmPassword,
                        label = { Text("Konfirmasi password baru") },
                        enabled = !form.isSaving,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = form.confirmPasswordError != null,
                        supportingText = form.confirmPasswordError?.let { message ->
                            { Text(message) }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        )
                    )

                    form.errorMessage?.let { message ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.savePassword()
                        },
                        enabled = !form.isSaving,
                        shape = PillShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            if (form.isSaving) "Menyimpan…"
                            else "Simpan password baru"
                        )
                    }
                }

                PasswordRecoveryState.Completed -> {
                    Text(
                        "Password berhasil diperbarui",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        "Gunakan password baru saat masuk kembali.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onDone,
                        shape = PillShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kembali ke akun")
                    }
                }
            }
        }
    }
}
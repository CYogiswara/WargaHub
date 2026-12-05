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
import androidx.compose.ui.unit.dp
import org.umn.wargahub.ui.theme.PillShape
import org.umn.wargahub.viewmodels.EditProfileViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import org.umn.wargahub.util.ProfileAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfilePage(
    viewModel: EditProfileViewModel,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    onAvatarSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    val context = LocalContext.current

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.selectAvatar(uri)
        }
    }

    LaunchedEffect(state.avatarSavedVersion) {
        if (state.avatarSavedVersion > 0) {
            onAvatarSaved()
        }
    }

    LaunchedEffect(state.savedProfile) {
        if (state.savedProfile != null) {
            onSaved()
        }
    }

    BackHandler(enabled = state.isSaving) {
        // Tunggu proses simpan selesai sebelum meninggalkan halaman.
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Edit profil") },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        enabled = !state.isSaving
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
            if (state.isLoading) {
                CircularProgressIndicator()
                Text("Memuat profil…")
            }

            state.errorMessage?.let { message ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (
                !state.isLoading &&
                !state.hasProfile &&
                state.sessionMatches
            ) {
                OutlinedButton(onClick = viewModel::refresh) {
                    Text("Coba lagi")
                }
            }

            if (state.hasProfile && state.sessionMatches) {
                val enabled = !state.isLoading && !state.isSaving

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val avatarModel: Any? = state.selectedAvatarUri
                        ?: state.avatarUrl?.takeIf { it.isNotBlank() }

                    ProfileAvatar(
                        model = avatarModel,
                        contentDescription = "Foto profil",
                        modifier = Modifier.size(104.dp)
                    )

                    OutlinedButton(
                        enabled = enabled,
                        shape = MaterialTheme.shapes.extraLarge,
                        onClick = {
                            focusManager.clearFocus()
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    ) {
                        Text("Pilih foto")
                    }

                    Text(
                        text = "JPEG, PNG, atau WebP • Maksimal 5 MiB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (state.selectedAvatarUri != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.saveAvatar(context) },
                                enabled = enabled,
                                shape = PillShape
                            ) {
                                Text(
                                    if (state.isSaving) "Menyimpan…"
                                    else "Simpan foto"
                                )
                            }

                            TextButton(
                                onClick = { viewModel.selectAvatar(null) },
                                enabled = enabled
                            ) {
                                Text("Batal")
                            }
                        }
                    }

                    state.avatarErrorMessage?.let { message ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (
                        state.avatarSavedVersion > 0 &&
                        state.selectedAvatarUri == null &&
                        state.avatarErrorMessage == null
                    ) {
                        Text(
                            text = "Foto profil diperbarui.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = viewModel::updateDisplayName,
                    label = { Text("Nama lengkap") },
                    enabled = enabled,
                    singleLine = true,
                    isError = state.displayNameError != null,
                    supportingText = state.displayNameError?.let { message ->
                        { Text(message) }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    )
                )

                OutlinedTextField(
                    value = state.username,
                    onValueChange = viewModel::updateUsername,
                    label = { Text("Username") },
                    prefix = { Text("@") },
                    enabled = enabled,
                    singleLine = true,
                    isError = state.usernameError != null,
                    supportingText = {
                        Text(
                            state.usernameError
                                ?: "Opsional. Username harus unik."
                        )
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    )
                )

                OutlinedTextField(
                    value = state.location,
                    onValueChange = viewModel::updateLocation,
                    label = { Text("Lokasi profil") },
                    placeholder = { Text("Contoh: Tangerang, Indonesia") },
                    supportingText = {
                        Text("Opsional. Kota atau wilayah tempat tinggal.")
                    },
                    enabled = enabled,
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    )
                )

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.save()
                    },
                    enabled = enabled,
                    shape = PillShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(10.dp))
                    }

                    Text(
                        if (state.isSaving) "Menyimpan…"
                        else "Simpan perubahan"
                    )
                }
            }
        }
    }
}
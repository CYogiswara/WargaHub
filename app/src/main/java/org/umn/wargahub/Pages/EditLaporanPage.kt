package org.umn.wargahub.Pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.umn.wargahub.R
import org.umn.wargahub.data.LaporanItem
import org.umn.wargahub.ui.theme.PillShape
import org.umn.wargahub.util.IncidentLocationSelector
import org.umn.wargahub.util.ReportConnectionBanner
import org.umn.wargahub.util.ReportTagFilter
import org.umn.wargahub.util.rememberInternetConnectionState
import org.umn.wargahub.viewmodels.EditLaporanViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditLaporanPage(
    viewModel: EditLaporanViewModel,
    onBackClick: () -> Unit,
    onPickLocation: () -> Unit,
    onSaved: (LaporanItem) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val isOnline by rememberInternetConnectionState()

    // Tampilkan juga tag lama yang tidak ada di daftar standar.
    val tagOptions = remember(viewModel.original.tags) {
        (REPORT_TAGS + viewModel.original.tags).distinct()
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.report_edit_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // ── Foto (hanya ditampilkan, tidak bisa diganti) ─────────
            if (viewModel.original.imgUrl.isNotBlank()) {
                AsyncImage(
                    model = viewModel.original.imgUrl,
                    contentDescription = viewModel.original.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = stringResource(R.string.report_edit_photo_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── 1. Title ─────────────────────────────────────────────
            FieldLabel("Title", labelSpacer = 6.dp)
            EditTextField(
                value = viewModel.title,
                onValueChange = {
                    viewModel.title = it
                    viewModel.titleError = null
                },
                error = viewModel.titleError,
                singleLine = true,
                imeAction = ImeAction.Next,
                onIme = { focusManager.moveFocus(FocusDirection.Down) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── 2. Incident Location ─────────────────────────────────
            FieldLabel("Incident Location", labelSpacer = 8.dp)
            IncidentLocationSelector(
                locationValue = viewModel.location,
                errorMessage = viewModel.locationError,
                onPickLocation = onPickLocation,
                onLocationChanged = { locationStr, lat, lng, _ ->
                    viewModel.updateIncidentLocation(locationStr, lat, lng)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── 3. Tags ──────────────────────────────────────────────
            Text(
                text = "Select Tags",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Choose categories that best describe the situation",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                tagOptions.forEach { tag ->
                    ReportTagFilter(
                        tag = tag,
                        selected = viewModel.selectedTags.contains(tag),
                        onClick = { viewModel.toggleTag(tag) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── 4. Description ───────────────────────────────────────
            FieldLabel("Detailed Description", labelSpacer = 6.dp)
            EditTextField(
                value = viewModel.description,
                onValueChange = {
                    viewModel.description = it
                    viewModel.descriptionError = null
                },
                error = viewModel.descriptionError,
                singleLine = false,
                imeAction = ImeAction.Done,
                onIme = { focusManager.clearFocus() },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Edit hanya bisa dilakukan saat online.
            if (isOnline != true) {
                ReportConnectionBanner(isOnline = isOnline)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = { viewModel.save(onSaved) },
                enabled = !viewModel.isSaving && isOnline == true && viewModel.hasChanges,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = PillShape
            ) {
                if (viewModel.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = stringResource(
                        if (viewModel.isSaving) R.string.report_saving
                        else R.string.report_edit_save_action
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            viewModel.saveError?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String, labelSpacer: Dp = 6.dp) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(labelSpacer))
}

@Composable
private fun EditTextField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    singleLine: Boolean,
    imeAction: ImeAction,
    onIme: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        isError = error != null,
        supportingText = error?.let { msg ->
            { Text(msg, color = MaterialTheme.colorScheme.error) }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { onIme() },
            onDone = { onIme() }
        ),
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            errorBorderColor = MaterialTheme.colorScheme.error
        ),
        singleLine = singleLine
    )
}

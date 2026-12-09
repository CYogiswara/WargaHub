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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.umn.wargahub.R
import org.umn.wargahub.ui.theme.PillShape
import org.umn.wargahub.util.IncidentLocationSelector
import org.umn.wargahub.util.ReportConnectionBanner
import org.umn.wargahub.util.ReportTagFilter
import org.umn.wargahub.util.UploadMediaBox
import org.umn.wargahub.util.rememberInternetConnectionState
import org.umn.wargahub.viewmodels.InputFormViewmodel

// Daftar tag yang bisa dipilih saat membuat atau mengedit laporan.
internal val REPORT_TAGS = listOf("Trend", "Lost Items", "Traffic", "Accident", "Crime", "Weather", "Event")

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddLaporanScreen(
    onBackClicked: () -> Unit,
    onLaporanSaved: (String) -> Unit,
    viewModel: InputFormViewmodel,
    onPickLocation: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.report_create_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            // ── Upload media box ─────────────────────────────
            UploadMediaBox(
                selectedImageUri = viewModel.selectedImageUri,
                onImageSelected = { uri -> viewModel.selectedImageUri = uri }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── 1. Title ──────────────────────────────────────
            Text(
                text = "Title",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = viewModel.title,
                onValueChange = {
                    viewModel.title = it
                    if (viewModel.titleError != null) viewModel.titleError = null
                },
                placeholder = {
                    Text(
                        "What is happening? E.g., 'Flooded street on Maple'",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                isError = viewModel.titleError != null,
                supportingText = viewModel.titleError?.let { msg ->
                    { Text(msg, color = MaterialTheme.colorScheme.error) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    errorBorderColor = MaterialTheme.colorScheme.error
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── 2. Incident Location ──────────────────────────
            Text(
                text = "Incident Location",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            IncidentLocationSelector(
                locationValue = viewModel.location,
                errorMessage = viewModel.locationError,
                onPickLocation = onPickLocation,
                onLocationChanged = { locationStr, lat, lng, roadName ->
                    viewModel.updateIncidentLocation(
                        name = locationStr,
                        lat = lat,
                        lng = lng,
                        road = roadName
                    )
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── 3. Select Tags ────────────────────────────────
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
                REPORT_TAGS.forEach { tag ->
                    ReportTagFilter(
                        tag = tag,
                        selected = viewModel.selectedTags.contains(tag),
                        onClick = { viewModel.toggleTag(tag) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── 4. Detailed Description ───────────────────────
            Text(
                text = "Detailed Description",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = viewModel.description,
                onValueChange = {
                    viewModel.description = it
                    if (viewModel.descriptionError != null) viewModel.descriptionError = null
                },
                placeholder = {
                    Text(
                        "Explain the situation. Include scope, alternative routes or safety hazards...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                },
                isError = viewModel.descriptionError != null,
                supportingText = viewModel.descriptionError?.let { msg ->
                    { Text(msg, color = MaterialTheme.colorScheme.error) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    errorBorderColor = MaterialTheme.colorScheme.error
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            val isOnline by rememberInternetConnectionState()
            ReportConnectionBanner(isOnline = isOnline)
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.submit(context, onSuccess = onLaporanSaved) },
                enabled = !viewModel.isLoading,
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
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = stringResource(
                        when {
                            viewModel.isLoading -> R.string.report_saving
                            isOnline == true -> R.string.report_publish_action
                            else -> R.string.report_save_action
                        }
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            viewModel.submitError?.let { msg ->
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

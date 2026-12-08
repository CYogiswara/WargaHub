package org.umn.wargahub.Pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.umn.wargahub.R
import org.umn.wargahub.ui.theme.IntroductionBackdrop
import org.umn.wargahub.ui.theme.IntroductionContent
import org.umn.wargahub.ui.theme.PillShape

@Composable
fun AuthIntroductionPage(
    onSignIn: () -> Unit,
    onSignUp: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IntroductionBackdrop)
    ) {
        Image(
            painter = painterResource(R.drawable.welcome_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            IntroductionBackdrop.copy(alpha = 0.30f),
                            IntroductionBackdrop.copy(alpha = 0.45f),
                            IntroductionBackdrop.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = IntroductionContent
                )

                Text(
                    text = "WargaHub",
                    style = MaterialTheme.typography.titleLarge,
                    color = IntroductionContent
                )
            }

            Spacer(Modifier.height(120.dp))

            Surface(
                color = IntroductionContent.copy(alpha = 0.16f),
                contentColor = IntroductionContent,
                shape = PillShape
            ) {
                Text(
                    text = "INFORMASI DARI WARGA, UNTUK WARGA",
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 8.dp
                    )
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "PANTAU,\nLAPORKAN\nKEJADIAN",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = IntroductionContent
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Pantau jalan rusak, kemacetan, hingga " +
                        "kejadian di sekitarmu. Simpan laporan " +
                        "meski tanpa sinyal.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = IntroductionContent.copy(alpha = 0.85f)
            )

            Spacer(Modifier.height(36.dp))

            Button(
                onClick = onSignIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IntroductionContent,
                    contentColor = IntroductionBackdrop
                )
            ) {
                Text("Masuk")
            }

            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = IntroductionContent.copy(alpha = 0.30f)
                )

                Text(
                    text = "atau",
                    style = MaterialTheme.typography.bodySmall,
                    color = IntroductionContent.copy(alpha = 0.75f)
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = IntroductionContent.copy(alpha = 0.30f)
                )
            }

            OutlinedButton(
                onClick = onSignUp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = PillShape,
                border = BorderStroke(
                    1.dp,
                    IntroductionContent.copy(alpha = 0.70f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = IntroductionContent
                )
            ) {
                Text("Buat akun")
            }
        }
    }
}
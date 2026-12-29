package com.tkofficial.faabox.feature.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.tkofficial.faabox.core.components.FaaBoxLogoMark
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val palette = FaaBoxThemeTokens.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = palette.textPrimary)
            }
            Text(
                text = stringResource(R.string.about_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassPanel(contentPadding = PaddingValues(20.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FaaBoxLogoMark(size = 64.dp)
                        Spacer(Modifier.height(6.dp))
                        Text("FaaBox", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                        Text(stringResource(R.string.about_version_label, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.labelLarge, color = palette.accent)
                        Text(stringResource(R.string.developer_credit), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                }
            }
            item {
                GlassPanel(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.about_backend_label), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text(FaaBoxConfig.BASE_URL, style = MaterialTheme.typography.bodySmall, color = palette.accent)
                        Text(stringResource(R.string.about_architecture), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Text(stringResource(R.string.about_disclaimer), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
            }
            item {
                GlassPanel(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.about_licenses), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text(
                            "Jetpack Compose · Material 3 · Navigation Compose · Room · DataStore · Kotlin Coroutines · Retrofit · OkHttp · Moshi · Coil",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

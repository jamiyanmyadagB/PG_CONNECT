package com.pgconnect.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pgconnect.app.BuildConfig
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

@Composable
fun ServerStatusScreen(viewModel: ServerStatusViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WaveSheetScaffold(
        header = {
            Text("Server status", style = PgType.headline, color = PgPalette.OnDark.compose)
            Text(
                "Readiness probe against ${BuildConfig.API_ORIGIN}",
                style = PgType.caption,
                color = PgPalette.OnDarkSecondary.compose,
            )
        },
        body = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (uiState) {
                    ServerStatusUiState.Loading -> CircularProgressIndicator()
                    is ServerStatusUiState.Success -> {
                        Text(
                            text = "READY",
                            style = PgType.headline,
                            color = PgPalette.TextPrimary.compose,
                        )
                        Text(
                            text = "Status: ${(uiState as ServerStatusUiState.Success).status}",
                            style = PgType.body,
                            color = PgPalette.TextPrimary.compose,
                        )
                    }
                    is ServerStatusUiState.Error -> {
                        Text(
                            text = "NOT READY",
                            style = PgType.headline,
                            color = PgPalette.TextPrimary.compose,
                        )
                        Text(
                            text = (uiState as ServerStatusUiState.Error).message,
                            style = PgType.body,
                            color = PgPalette.TextSecondary.compose,
                        )
                    }
                }
                Spacer(Modifier.height(PgSpacing.md))
                Button(onClick = viewModel::refresh) { Text("Retry") }
            }
        },
    )
}

package com.pgconnect.app.auth.ui.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.auth.data.AuthRepository
import com.pgconnect.app.auth.data.TokenStorage
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel
    @Inject
    constructor(
        private val tokenStorage: TokenStorage,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        var destination by mutableStateOf<String?>(null)
            private set

        init {
            viewModelScope.launch {
                delay(1000)
                // Always start on Login screen; do not auto-login from stored tokens
                // so a fresh launch opens Login / Role Selection every time.
                tokenStorage.clearAll()
                destination = "login"
            }
        }
    }

@Composable
fun SplashScreen(
    viewModel: SplashViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit,
) {
    val destination by viewModel::destination
    LaunchedEffect(destination) {
        destination?.let { onNavigate(it) }
    }

    WaveSheetScaffold(
        modifier = Modifier.fillMaxSize().testTag("splash-screen"),
        header = {
            Spacer(Modifier.height(PgSpacing.xxl))
            Text(
                text = "PGConnect",
                style = PgType.display,
                color = PgPalette.OnDark.compose,
            )
            Text(
                text = "One platform · Three dashboards",
                style = PgType.body,
                color = PgPalette.OnDarkSecondary.compose,
            )
        },
        body = {
            Column(
                modifier = Modifier.fillMaxSize().padding(PgSpacing.lg),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(PgSize.iconLg),
                    color = PgPalette.TextPrimary.compose,
                    strokeWidth = 3.dp,
                )
                Spacer(Modifier.height(PgSpacing.md))
                Text(
                    text = "Smarter PG management. Happier stays.",
                    style = PgType.body,
                    color = PgPalette.TextSecondary.compose,
                )
            }
        },
    )
}

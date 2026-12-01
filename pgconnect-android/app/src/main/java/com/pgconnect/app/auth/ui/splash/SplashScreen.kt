package com.pgconnect.app.auth.ui.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.auth.data.AuthRepository
import com.pgconnect.app.auth.data.TokenStorage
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
                if (tokenStorage.hasTokens()) {
                    val result = authRepository.getMe()
                    if (result.isSuccess) {
                        val user = result.getOrNull()!!
                        destination = when (user.status) {
                            "PENDING_ALLOCATION" -> "waiting"
                            "PENDING_ONBOARDING" -> "create_pg"
                            else -> "dashboard/${user.role}"
                        }
                    } else {
                        val refreshResult = authRepository.refresh()
                        if (refreshResult.isSuccess) {
                            val userResult = authRepository.getMe()
                            if (userResult.isSuccess) {
                                val user = userResult.getOrNull()!!
                                destination = when (user.status) {
                                    "PENDING_ALLOCATION" -> "waiting"
                                    "PENDING_ONBOARDING" -> "create_pg"
                                    else -> "dashboard/${user.role}"
                                }
                            } else {
                                destination = "login"
                            }
                        } else {
                            destination = "login"
                        }
                    }
                } else {
                    destination = "login"
                }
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

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "PGConnect", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }
    }
}

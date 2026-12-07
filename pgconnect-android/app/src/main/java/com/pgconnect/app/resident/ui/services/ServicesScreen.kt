package com.pgconnect.app.resident.ui.services

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class HygieneStandard(val title: String, val detail: String, val schedule: String)

private val HYGIENE_STANDARDS = listOf(
    HygieneStandard("Room cleaning", "Floor swept and mopped, dusting, bin emptied", "Daily"),
    HygieneStandard("Bathroom sanitation", "Toilet, washbasin and shower disinfected", "Daily"),
    HygieneStandard("Drinking water", "RO filter checked and storage tank cleaned", "Weekly"),
    HygieneStandard("Common area hygiene", "Corridors, stairs, lounge and dining wiped down", "Daily"),
    HygieneStandard("Pest control", "Professional spray for rooms and common areas", "Monthly"),
    HygieneStandard("Laundry area", "Machines wiped, lint cleared, drying area tidied", "Twice a week"),
)

/** Services: the PG's cleaning and hygiene standards plus a resident satisfaction rating. */
@Composable
fun ServicesScreen(
    viewModel: ServicesViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    var rating by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { viewModel.loadLastRating() }

    SheetScreenScaffold(
        title = "Services",
        subtitle = "Cleaning and hygiene standards",
        onBack = onBack,
        modifier = Modifier.testTag("services-screen"),
    ) {
        SectionTitle("Hygiene checklist")
        HYGIENE_STANDARDS.forEach { standard ->
            HygieneCard(standard)
        }

        SectionTitle("Rate hygiene satisfaction")
        NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
            Column(
                modifier = Modifier.padding(PgSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
            ) {
                Text(
                    text = "How satisfied are you with cleaning and hygiene in your PG?",
                    style = PgType.body,
                    color = PgPalette.TextPrimary.compose,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..5).forEach { star ->
                        val selected = star <= rating
                        Text(
                            text = if (selected) "★" else "☆",
                            style = PgType.headline,
                            color = if (selected) PgPalette.Pending.compose else PgPalette.TextSecondary.compose,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { rating = star }
                                .padding(PgSpacing.xxs)
                                .size(PgSize.iconLg + PgSpacing.xs),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(
                        text = if (rating == 0) "Tap to rate" else "$rating / 5",
                        style = PgType.caption,
                        color = PgPalette.TextSecondary.compose,
                    )
                }
                Button(
                    onClick = { viewModel.submitHygieneRating(rating) },
                    enabled = rating in 1..5 && !uiState.isSubmitting,
                    shape = PgRadius.pillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalRolePalette.current.strong.compose,
                        contentColor = LocalRolePalette.current.onStrong.compose,
                    ),
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
                ) {
                    Text(
                        text = if (uiState.isSubmitting) "Sending…" else "Submit rating",
                        style = PgType.label,
                    )
                }
                uiState.confirmation?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Paid.compose)
                }
                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }
                if (uiState.lastRating > 0 && uiState.confirmation == null) {
                    Text(
                        text = "Your last submitted rating: ${uiState.lastRating} / 5",
                        style = PgType.caption,
                        color = PgPalette.TextSecondary.compose,
                    )
                }
            }
        }
    }
}

@Composable
private fun HygieneCard(standard: HygieneStandard) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(PgSize.avatar)
                    .clip(CircleShape)
                    .background(palette.fill.compose.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(PgIcons.Check),
                    contentDescription = null,
                    tint = palette.strong.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = standard.title, style = PgType.bodyStrong, color = PgPalette.TextPrimary.compose)
                Text(text = standard.detail, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
            Text(text = standard.schedule, style = PgType.caption, color = palette.strong.compose)
        }
    }
}


data class ServicesUiState(
    val isSubmitting: Boolean = false,
    val confirmation: String? = null,
    val error: String? = null,
    val lastRating: Int = 0,
)

@HiltViewModel
class ServicesViewModel
    @Inject
    constructor(private val residentApi: ResidentApi) : ViewModel() {
        private val _uiState = MutableStateFlow(ServicesUiState())
        val uiState: StateFlow<ServicesUiState> = _uiState.asStateFlow()

        fun loadLastRating() {
            viewModelScope.launch {
                runCatching { residentApi.getMyFeedback() }
                    .onSuccess { feedback ->
                        val last = feedback.firstOrNull { it.kind == "hygiene" }?.rating ?: 0
                        _uiState.value = _uiState.value.copy(lastRating = last)
                    }
            }
        }

        fun submitHygieneRating(rating: Int) {
            if (rating !in 1..5) {
                _uiState.value = _uiState.value.copy(error = "Pick a rating from 1 to 5.")
                return
            }
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isSubmitting = true, error = null, confirmation = null)
                try {
                    residentApi.submitFeedback("hygiene", rating, null)
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        confirmation = "Thanks! Your $rating/5 hygiene rating was recorded.",
                        lastRating = rating,
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        error = e.message ?: "Couldn't submit your rating. Please try again.",
                    )
                }
            }
        }
    }

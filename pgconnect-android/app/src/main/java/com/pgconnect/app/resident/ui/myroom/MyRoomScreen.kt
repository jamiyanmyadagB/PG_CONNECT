package com.pgconnect.app.resident.ui.myroom

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.NeuTextField
import com.pgconnect.app.designsystem.components.PillStrip
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.domain.RoomResponse
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.ValueRow

private val STANDARD_AMENITIES = listOf(
    "High-Speed Wi-Fi",
    "RO Drinking Water",
    "Power Backup",
    "Housekeeping",
    "Laundry",
    "CCTV Security",
    "Geyser",
    "Study Desk",
)

/** My room: allocation details, the full amenity list and the offline room assistant. */
@Composable
fun MyRoomScreen(
    viewModel: MyRoomViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()

    SheetScreenScaffold(
        title = "My room",
        subtitle = "Bed, amenities and rent",
        onBack = onBack,
        modifier = Modifier.testTag("my-room-screen"),
    ) {
        when {
            uiState.isLoading -> LoadingSkeleton(rows = 3, label = "Loading your room")
            uiState.error != null -> ErrorState(
                title = "Couldn't load your room",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.loadMyRoom() },
            )
            else -> {
                val room = uiState.room
                if (room == null || !room.hasAllocation) {
                    EmptyState(
                        icon = PgIcons.Bed,
                        title = "No room allocated yet",
                        message = "Please contact your caretaker or owner for room allocation.",
                        actionLabel = "Check again",
                        onAction = { viewModel.loadMyRoom() },
                    )
                } else {
                    RoomCard(room = room)
                    val amenities = (room.amenities + STANDARD_AMENITIES)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinctBy { it.lowercase() }
                    SectionTitle("Amenities")
                    AmenityCard(amenities = amenities)
                    if (room.roommates.isNotEmpty()) {
                        SectionTitle("Roommates")
                        RoommateCard(roommates = room.roommates)
                    }
                }
                SectionTitle("AI room & PG assistant")
                RoomAssistantCard()
            }
        }
    }
}

@Composable
private fun RoomCard(room: RoomResponse) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
        Column(
            modifier = Modifier.padding(PgSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.fill.compose.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(PgIcons.Bed),
                        contentDescription = null,
                        tint = palette.strong.compose,
                        modifier = Modifier.size(PgSize.iconLg),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Room ${room.roomNumber}",
                        style = PgType.headline,
                        color = PgPalette.TextPrimary.compose,
                    )
                    val meta = listOfNotNull(
                        room.floor.takeIf { it.isNotEmpty() }?.let { "Floor $it" },
                        room.type.takeIf { it.isNotEmpty() },
                        room.bedLabel.takeIf { it.isNotEmpty() },
                    ).joinToString(" · ")
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = PgType.caption,
                            color = PgPalette.TextSecondary.compose,
                        )
                    }
                }
            }
            Spacer(Modifier.height(PgSpacing.xs))
            ValueRow("Rent", "₹${room.rentPaise / 100} / month")
            ValueRow("Deposit", "₹${room.depositPaise / 100}")
            if (room.startDate.isNotEmpty()) {
                ValueRow("Staying since", room.startDate)
            }
        }
    }
}

@Composable
private fun AmenityCard(amenities: List<String>) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            amenities.forEach { amenity ->
                Row(
                    modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(PgIcons.Check),
                        contentDescription = null,
                        tint = palette.strong.compose,
                        modifier = Modifier.size(PgSize.iconSm),
                    )
                    Text(
                        text = amenity,
                        style = PgType.body,
                        color = PgPalette.TextPrimary.compose,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomAssistantCard() {
    val palette = LocalRolePalette.current
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<RoomAssistant.Answer?>(null) }
    val suggestions = remember { RoomAssistant.suggestions() }

    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(PgIcons.Sparkle),
                    contentDescription = null,
                    tint = palette.strong.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
                Text(
                    text = "Ask about your room or PG",
                    style = PgType.title,
                    color = PgPalette.TextPrimary.compose,
                )
            }
            Text(
                text = "Instant answers, works offline. No network needed.",
                style = PgType.caption,
                color = PgPalette.TextSecondary.compose,
            )
            NeuTextField(
                value = question,
                onValueChange = { question = it },
                label = "Your question",
                placeholder = "e.g. When does the geyser run?",
                leadingIcon = PgIcons.Search,
            )
            PillStrip(
                items = suggestions,
                selectedIndex = -1,
                onSelect = { index ->
                    question = suggestions[index]
                    answer = RoomAssistant.answer(suggestions[index])
                },
                label = "Quick topics",
            )
            Button(
                onClick = { answer = RoomAssistant.answer(question) },
                enabled = question.isNotBlank(),
                shape = PgRadius.pillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.strong.compose,
                    contentColor = palette.onStrong.compose,
                ),
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
            ) {
                Text("Ask assistant", style = PgType.label)
            }
            answer?.let { result ->
                NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
                    Column(
                        modifier = Modifier.padding(PgSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
                    ) {
                        Text(
                            text = result.title,
                            style = PgType.bodyStrong,
                            color = PgPalette.TextPrimary.compose,
                        )
                        Text(
                            text = result.detail,
                            style = PgType.body,
                            color = PgPalette.TextSecondary.compose,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoommateCard(roommates: List<String>) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            roommates.forEach { roommate ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(PgSize.avatar)
                            .clip(PgRadius.pillShape)
                            .background(palette.fill.compose.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = roommate
                                .trim()
                                .take(2)
                                .uppercase()
                                .ifEmpty { "PG" },
                            style = PgType.caption,
                            color = palette.strong.compose,
                        )
                    }
                    Text(
                        text = roommate,
                        style = PgType.body,
                        color = PgPalette.TextPrimary.compose,
                    )
                }
            }
        }
    }
}
